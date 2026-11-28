package com.example.inventario_movil.data.repository

import com.example.inventario_movil.data.api.IndicadoresApiService
import com.example.inventario_movil.data.api.InventarioApiService
import com.example.inventario_movil.data.api.UsuariosApiService
import com.example.inventario_movil.data.model.Categoria
import com.example.inventario_movil.data.model.IndicadorItemDto
import com.example.inventario_movil.data.model.MindicadorResponse
import com.example.inventario_movil.data.model.MovimientoInventario
import com.example.inventario_movil.data.model.Producto
import com.example.inventario_movil.data.model.Rol
import com.example.inventario_movil.data.model.TipoMovimiento
import com.example.inventario_movil.data.model.Usuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class RepositorioInventarioTest : StringSpec({

    fun crearRepoConMocks(): Triple<RepositorioInventario, InventarioApiService, Pair<UsuariosApiService, IndicadoresApiService>> {
        val invApi = mockk<InventarioApiService>()
        val usrApi = mockk<UsuariosApiService>()
        val indApi = mockk<IndicadoresApiService>()
        val repo = RepositorioInventario(invApi, usrApi, indApi)
        return Triple(repo, invApi, Pair(usrApi, indApi))
    }

    "sincronizarConServidorRemoto actualiza productos, categorias, movimientos y usuarios cuando hay conexion" {
        runTest {
            val (repo, invApi, otros) = crearRepoConMocks()
            val (usrApi, _) = otros

            val prodRemoto = Producto("SKU-REM-01", "Router Remoto", "Desc", "CAT-01", "Redes", "Cisco", 9, 2, precioClp = 99990L)
            val catRemota = Categoria("CAT-99", "Cloud", "Servicios")
            val movRemoto = MovimientoInventario("MOV-99", "SKU-REM-01", "Router Remoto", TipoMovimiento.ENTRADA, 5, "USR-1", "Admin", Rol.ADMIN, "28-11-2026 10:00", "Alta")
            val usrRemoto = Usuario("USR-99", "remoto", "Remoto User", "r@cl.cl", "123", Rol.ADMIN)

            coEvery { invApi.obtenerProductos() } returns Response.success(listOf(prodRemoto))
            coEvery { invApi.obtenerCategorias() } returns Response.success(listOf(catRemota))
            coEvery { invApi.obtenerMovimientos() } returns Response.success(listOf(movRemoto))
            coEvery { usrApi.obtenerUsuarios() } returns Response.success(listOf(usrRemoto))

            val ok = repo.sincronizarConServidorRemoto()

            ok.shouldBeTrue()
            repo.conectadoBackend.value.shouldBeTrue()
            repo.productos.value shouldBe listOf(prodRemoto)
            repo.categorias.value shouldBe listOf(catRemota)
            repo.movimientos.value shouldBe listOf(movRemoto)
            repo.usuarios.value shouldBe listOf(usrRemoto)
        }
    }

    "sincronizarConServidorRemoto mantiene respaldo local si el backend falla" {
        runTest {
            val (repo, invApi, otros) = crearRepoConMocks()
            val (usrApi, _) = otros

            coEvery { invApi.obtenerProductos() } throws RuntimeException("Sin red")
            coEvery { usrApi.obtenerUsuarios() } throws RuntimeException("Sin red")

            val ok = repo.sincronizarConServidorRemoto()

            ok.shouldBeFalse()
            repo.conectadoBackend.value.shouldBeFalse()
            repo.productos.value.isNotEmpty().shouldBeTrue()
        }
    }

    "cargarIndicadoresClp parsea UF, UTM e IPC en CLP y maneja errores HTTP y de red" {
        runTest {
            val (repo, _, otros) = crearRepoConMocks()
            val (_, indApi) = otros

            val dto = MindicadorResponse(
                fecha = "2026-11-28T03:00:00.000Z",
                uf = IndicadorItemDto("uf", "UF", "Pesos", "2026-11-28", 38500.0),
                utm = IndicadorItemDto("utm", "UTM", "Pesos", "2026-11-28", 67294.0),
                ipc = IndicadorItemDto("ipc", "IPC", "Porcentaje", "2026-11-28", 0.4)
            )
            coEvery { indApi.obtenerIndicadoresClp() } returns Response.success(dto)

            val resOk = repo.cargarIndicadoresClp()
            resOk.isSuccess.shouldBeTrue()
            repo.indicadoresClp.value?.valorUfClp shouldBe 38500.0
            repo.indicadoresClp.value?.valorUtmClp shouldBe 67294.0
            repo.errorIndicadores.value shouldBe null

            coEvery { indApi.obtenerIndicadoresClp() } returns Response.error(503, "error".toResponseBody())
            val resHttpErr = repo.cargarIndicadoresClp()
            resHttpErr.isFailure.shouldBeTrue()
            repo.errorIndicadores.value shouldNotBe null

            coEvery { indApi.obtenerIndicadoresClp() } throws RuntimeException("Timeout")
            val resNetErr = repo.cargarIndicadoresClp()
            resNetErr.isFailure.shouldBeTrue()
            repo.errorIndicadores.value shouldBe "Sin conexión con mindicador.cl"
        }
    }

    "autenticar y autenticarRemoto validan credenciales locales y remotas con fallback" {
        runTest {
            val (repo, _, otros) = crearRepoConMocks()
            val (usrApi, _) = otros

            // Local por usuario y correo
            repo.autenticar("cbodega", "bodega123").isSuccess.shouldBeTrue()
            repo.autenticar("carlos.bodega@digitaltotal.cl", "bodega123").isSuccess.shouldBeTrue()
            repo.autenticar("inexistente", "123").isFailure.shouldBeTrue()
            repo.autenticar("cbodega", "mala").isFailure.shouldBeTrue()

            // Remoto 200
            val admin = repo.usuariosPredeterminados.last()
            coEvery { usrApi.login(any()) } returns Response.success(admin)
            repo.autenticarRemoto("eadmin", "admin123").getOrNull() shouldBe admin

            // Remoto 401
            coEvery { usrApi.login(any()) } returns Response.error(401, "unauthorized".toResponseBody())
            repo.autenticarRemoto("eadmin", "wrong").isFailure.shouldBeTrue()

            // Remoto 500 -> fallback local
            coEvery { usrApi.login(any()) } returns Response.error(500, "err".toResponseBody())
            repo.autenticarRemoto("cbodega", "bodega123").isSuccess.shouldBeTrue()

            // Excepción red -> fallback local
            coEvery { usrApi.login(any()) } throws RuntimeException("offline")
            repo.autenticarRemoto("aventas", "ventas123").isSuccess.shouldBeTrue()
        }
    }

    "registrarMovimiento valida ENTRADA, SALIDA, AJUSTE, errores de stock y sincroniza con API" {
        runTest {
            val (repo, invApi, _) = crearRepoConMocks()
            val usuario = repo.usuariosPredeterminados.first()
            val sku = repo.productos.value.first().sku
            val stockInicial = repo.productos.value.first().cantidadDisponible

            coEvery { invApi.registrarMovimiento(any()) } answers { Response.success(firstArg()) }

            // Validaciones
            repo.registrarMovimiento(sku, TipoMovimiento.ENTRADA, 0, usuario, "").isFailure.shouldBeTrue()
            repo.registrarMovimiento("SKU-NO-EXISTE", TipoMovimiento.ENTRADA, 2, usuario, "").isFailure.shouldBeTrue()
            repo.registrarMovimiento(sku, TipoMovimiento.SALIDA, stockInicial + 100, usuario, "").isFailure.shouldBeTrue()

            // ENTRADA
            repo.registrarMovimiento(sku, TipoMovimiento.ENTRADA, 5, usuario, "Ingreso").isSuccess.shouldBeTrue()
            repo.productos.value.first { it.sku == sku }.cantidadDisponible shouldBe (stockInicial + 5)

            // SALIDA
            repo.registrarMovimiento(sku, TipoMovimiento.SALIDA, 3, usuario, "").isSuccess.shouldBeTrue()
            repo.productos.value.first { it.sku == sku }.cantidadDisponible shouldBe (stockInicial + 2)

            // AJUSTE con fallback de red
            coEvery { invApi.registrarMovimiento(any()) } throws RuntimeException("offline")
            repo.registrarMovimiento(sku, TipoMovimiento.AJUSTE, 50, usuario, "Conteo físico").isSuccess.shouldBeTrue()
            repo.productos.value.first { it.sku == sku }.cantidadDisponible shouldBe 50

            // Rechazo 400 del servidor
            coEvery { invApi.registrarMovimiento(any()) } returns Response.error(400, "bad".toResponseBody())
            repo.registrarMovimiento(sku, TipoMovimiento.ENTRADA, 1, usuario, "Test").isFailure.shouldBeTrue()

            coVerify(atLeast = 3) { invApi.registrarMovimiento(any()) }
        }
    }

    "CRUD de productos (agregar, actualizar, eliminar y restablecer) funciona con API y validaciones" {
        runTest {
            val (repo, invApi, _) = crearRepoConMocks()
            val nuevo = Producto("SKU-CRUD-1", "UPS 1500VA", "Respaldo", "CAT-05", "Insumos", "APC", 6, 2, precioClp = 179990L)

            coEvery { invApi.agregarProducto(any()) } returns Response.success(nuevo)
            coEvery { invApi.actualizarProducto(any(), any()) } answers { Response.success(secondArg()) }
            coEvery { invApi.eliminarProducto(any()) } returns Response.success(null)

            // Crear
            repo.agregarProducto(nuevo).isSuccess.shouldBeTrue()
            // SKU duplicado local
            repo.agregarProducto(nuevo).isFailure.shouldBeTrue()

            // Actualizar (PUT)
            val editado = nuevo.copy(nombre = "UPS 2000VA Pro", precioClp = 219990L)
            repo.actualizarProducto(editado).isSuccess.shouldBeTrue()
            repo.productos.value.first { it.sku == "SKU-CRUD-1" }.nombre shouldBe "UPS 2000VA Pro"

            // Actualizar inexistente
            repo.actualizarProducto(nuevo.copy(sku = "SKU-NO")).isFailure.shouldBeTrue()

            // Eliminar (DELETE)
            repo.eliminarProducto("SKU-CRUD-1").isSuccess.shouldBeTrue()
            repo.productos.value.none { it.sku == "SKU-CRUD-1" }.shouldBeTrue()

            // Eliminar inexistente
            repo.eliminarProducto("SKU-NO").isFailure.shouldBeTrue()

            // Errores 409 / 400 del servidor
            coEvery { invApi.agregarProducto(any()) } returns Response.error(409, "conflict".toResponseBody())
            repo.agregarProducto(nuevo.copy(sku = "SKU-CONF")).isFailure.shouldBeTrue()

            coEvery { invApi.agregarProducto(any()) } returns Response.error(400, "bad".toResponseBody())
            repo.agregarProducto(nuevo.copy(sku = "SKU-BAD")).isFailure.shouldBeTrue()

            // Restablecer
            repo.restablecerDatosPredeterminados()
            repo.productos.value.isNotEmpty().shouldBeTrue()
        }
    }
})
