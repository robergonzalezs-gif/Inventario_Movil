package com.example.inventario_movil.ui

import com.example.inventario_movil.data.api.IndicadoresApiService
import com.example.inventario_movil.data.api.InventarioApiService
import com.example.inventario_movil.data.api.UsuariosApiService
import com.example.inventario_movil.data.model.IndicadorItemDto
import com.example.inventario_movil.data.model.MindicadorResponse
import com.example.inventario_movil.data.model.Rol
import com.example.inventario_movil.data.model.TipoMovimiento
import com.example.inventario_movil.data.repository.RepositorioInventario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class InventarioViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(dispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    fun crearViewModelOffline(): Pair<InventarioViewModel, RepositorioInventario> {
        val invApi = mockk<InventarioApiService>()
        val usrApi = mockk<UsuariosApiService>()
        val indApi = mockk<IndicadoresApiService>()

        coEvery { invApi.obtenerProductos() } throws RuntimeException("offline")
        coEvery { invApi.obtenerCategorias() } throws RuntimeException("offline")
        coEvery { invApi.obtenerMovimientos() } throws RuntimeException("offline")
        coEvery { invApi.agregarProducto(any()) } answers { Response.success(firstArg()) }
        coEvery { invApi.actualizarProducto(any(), any()) } answers { Response.success(secondArg()) }
        coEvery { invApi.eliminarProducto(any()) } returns Response.success(null)
        coEvery { invApi.registrarMovimiento(any()) } answers { Response.success(firstArg()) }
        coEvery { usrApi.obtenerUsuarios() } throws RuntimeException("offline")
        coEvery { usrApi.login(any()) } throws RuntimeException("offline")
        coEvery { indApi.obtenerIndicadoresClp() } returns Response.success(
            MindicadorResponse(
                fecha = "2026-11-28",
                uf = IndicadorItemDto("uf", "UF", "Pesos", "2026-11-28", 38500.0),
                utm = IndicadorItemDto("utm", "UTM", "Pesos", "2026-11-28", 67294.0),
                ipc = IndicadorItemDto("ipc", "IPC", "Porcentaje", "2026-11-28", 0.3)
            )
        )

        val repo = RepositorioInventario(invApi, usrApi, indApi)
        val vm = InventarioViewModel(repo, cargarAlIniciar = false)
        return vm to repo
    }

    "iniciarSesion autentica usuario valido, rechaza invalido y cerrarSesion limpia estado y filtros" {
        runTest(dispatcher) {
            val (vm, _) = crearViewModelOffline()
            var callbackEjecutado = false

            vm.iniciarSesion("cbodega", "clave_incorrecta") { callbackEjecutado = true }
            advanceUntilIdle()
            callbackEjecutado.shouldBeFalse()
            vm.estaAutenticado.value.shouldBeFalse()
            vm.errorLogin.value shouldNotBe null

            vm.limpiarErrorLogin()
            vm.errorLogin.value shouldBe null

            vm.iniciarSesion("cbodega", "bodega123") { callbackEjecutado = true }
            advanceUntilIdle()
            callbackEjecutado.shouldBeTrue()
            vm.estaAutenticado.value.shouldBeTrue()
            vm.usuarioActual.value?.rol shouldBe Rol.BODEGA

            vm.cambiarBusquedaQuery("Router")
            vm.seleccionarCategoria("CAT-01")
            vm.seleccionarFiltroMovimiento(FiltroLimiteMovimiento.ULTIMAS_10_ENTRADAS)

            vm.cerrarSesion()
            vm.estaAutenticado.value.shouldBeFalse()
            vm.usuarioActual.value shouldBe null
            vm.busquedaQuery.value shouldBe ""
            vm.categoriaSeleccionadaId.value shouldBe null
            vm.filtroMovimiento.value shouldBe FiltroLimiteMovimiento.NINGUNO
        }
    }

    "CRUD completo desde ViewModel (agregar, editar, eliminar y errores)" {
        runTest(dispatcher) {
            val (vm, repo) = crearViewModelOffline()
            val cantidadInicial = repo.productos.value.size

            vm.agregarProducto(
                sku = "SKU-TEST-999",
                nombre = "Servidor de Prueba",
                descripcion = "Servidor Dell PowerEdge",
                categoriaId = "CAT-02",
                marca = "Dell",
                cantidadInicial = 5,
                stockMinimo = 2,
                ubicacion = "Pasillo B",
                codigoBarras = "123456789",
                precioClp = 1250000L
            ) {}
            advanceUntilIdle()

            repo.productos.value.size shouldBe (cantidadInicial + 1)
            vm.obtenerProductoPorSku("SKU-TEST-999")?.precioClp shouldBe 1250000L

            // Editar producto
            vm.editarProducto(
                sku = "SKU-TEST-999",
                nombre = "Servidor Actualizado",
                descripcion = "Nueva desc",
                categoriaId = "CAT-02",
                marca = "Dell",
                cantidadDisponible = 8,
                stockMinimo = 3,
                ubicacion = "Rack 1",
                codigoBarras = "123456789",
                precioClp = 1350000L
            ) {}
            advanceUntilIdle()

            vm.obtenerProductoPorSku("SKU-TEST-999")?.nombre shouldBe "Servidor Actualizado"
            vm.obtenerProductoPorSku("SKU-TEST-999")?.cantidadDisponible shouldBe 8

            // Eliminar producto
            vm.eliminarProducto("SKU-TEST-999") {}
            advanceUntilIdle()
            vm.obtenerProductoPorSku("SKU-TEST-999") shouldBe null

            // Eliminar inexistente establece mensaje de error
            vm.eliminarProducto("SKU-INEXISTENTE") {}
            advanceUntilIdle()
            vm.mensajeUsuario.value shouldNotBe null
            vm.limpiarMensajeUsuario()
            vm.mensajeUsuario.value shouldBe null
        }
    }

    "registrarMovimiento actualiza stock para ENTRADA, SALIDA y AJUSTE y bloquea stock insuficiente" {
        runTest(dispatcher) {
            val (vm, _) = crearViewModelOffline()
            val sku = "SKU-TEL-101"

            // Sin usuario autenticado no registra
            vm.registrarMovimiento(sku, TipoMovimiento.ENTRADA, 5, "Sin login") {}
            advanceUntilIdle()
            vm.obtenerProductoPorSku(sku)?.cantidadDisponible shouldBe 15

            // Con usuario autenticado
            vm.iniciarSesion("eadmin", "admin123") {}
            advanceUntilIdle()

            vm.registrarMovimiento(sku, TipoMovimiento.ENTRADA, 5, "Compra") {}
            advanceUntilIdle()
            vm.obtenerProductoPorSku(sku)?.cantidadDisponible shouldBe 20

            vm.registrarMovimiento(sku, TipoMovimiento.SALIDA, 4, "Venta") {}
            advanceUntilIdle()
            vm.obtenerProductoPorSku(sku)?.cantidadDisponible shouldBe 16

            vm.registrarMovimiento(sku, TipoMovimiento.AJUSTE, 9, "Ajuste") {}
            advanceUntilIdle()
            vm.obtenerProductoPorSku(sku)?.cantidadDisponible shouldBe 9

            vm.registrarMovimiento(sku, TipoMovimiento.SALIDA, 999, "Exceso") {}
            advanceUntilIdle()
            vm.obtenerProductoPorSku(sku)?.cantidadDisponible shouldBe 9
        }
    }

    "uiState filtra por texto, categoria y movimientos, carga indicadores CLP y restablece datos" {
        runTest(dispatcher) {
            val (vm, _) = crearViewModelOffline()
            val job = launch { vm.uiState.collect {} }
            advanceUntilIdle()

            vm.recargarDatos()
            vm.recargarIndicadoresClp()
            advanceUntilIdle()

            val estadoBase = vm.uiState.first { it.productos.isNotEmpty() }
            estadoBase.productosBajoStock.shouldNotBeEmpty()
            estadoBase.indicadoresClp?.valorUfClp shouldBe 38500.0

            // Búsqueda por texto
            vm.cambiarBusquedaQuery("Cisco")
            advanceUntilIdle()
            vm.uiState.value.productosFiltrados.all { it.marca.contains("Cisco", ignoreCase = true) || it.nombre.contains("Cisco", ignoreCase = true) }.shouldBeTrue()
            vm.cambiarBusquedaQuery("")

            // Filtro categoría toggle
            vm.seleccionarCategoria("CAT-01")
            advanceUntilIdle()
            vm.uiState.value.productosFiltrados.all { it.categoriaId == "CAT-01" }.shouldBeTrue()
            vm.seleccionarCategoria("CAT-01") // deselecciona
            advanceUntilIdle()
            vm.categoriaSeleccionadaId.value shouldBe null

            // Filtros de límite de movimientos
            for (filtro in FiltroLimiteMovimiento.entries) {
                vm.seleccionarFiltroMovimiento(filtro)
                advanceUntilIdle()
            }

            // Restablecer
            vm.restablecerDatos()
            advanceUntilIdle()
            vm.filtroMovimiento.value shouldBe FiltroLimiteMovimiento.NINGUNO

            job.cancel()
        }
    }
})
