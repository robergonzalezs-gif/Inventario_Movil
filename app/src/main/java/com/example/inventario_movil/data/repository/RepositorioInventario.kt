package com.example.inventario_movil.data.repository

import com.example.inventario_movil.data.api.IndicadoresApiService
import com.example.inventario_movil.data.api.InventarioApiService
import com.example.inventario_movil.data.api.LoginRequest
import com.example.inventario_movil.data.api.RetrofitClient
import com.example.inventario_movil.data.api.UsuariosApiService
import com.example.inventario_movil.data.model.Categoria
import com.example.inventario_movil.data.model.IndicadoresEconomicosClp
import com.example.inventario_movil.data.model.MovimientoInventario
import com.example.inventario_movil.data.model.Producto
import com.example.inventario_movil.data.model.Rol
import com.example.inventario_movil.data.model.TipoMovimiento
import com.example.inventario_movil.data.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Repositorio central de Inventario Móvil TI.
 * Integra los microservicios propios Spring Boot + MySQL (ms-inventario y ms-usuarios)
 * y la API externa de indicadores económicos en CLP (mindicador.cl),
 * manteniendo respaldo local reactivo en caso de pérdida temporal de conectividad.
 */
class RepositorioInventario(
    private val inventarioApi: InventarioApiService = RetrofitClient.apiService,
    private val usuariosApi: UsuariosApiService = RetrofitClient.usuariosApiService,
    private val indicadoresApi: IndicadoresApiService = RetrofitClient.indicadoresApiService
) {

    val usuariosPredeterminados = listOf(
        Usuario("USR-001", "cbodega", "Carlos Bodega", "carlos.bodega@digitaltotal.cl", "bodega123", Rol.BODEGA),
        Usuario("USR-002", "aventas", "Ana Ventas", "ana.ventas@digitaltotal.cl", "ventas123", Rol.VENTAS),
        Usuario("USR-003", "msupervisor", "Mariano Supervisor", "mariano.sup@digitaltotal.cl", "super123", Rol.SUPERVISOR),
        Usuario("USR-004", "eadmin", "Elena Admin", "elena.admin@digitaltotal.cl", "admin123", Rol.ADMIN)
    )

    val categoriasPredeterminadas = listOf(
        Categoria("CAT-01", "Redes & Telecom", "Routers, Switches, Access Points y Antenas"),
        Categoria("CAT-02", "Cómputo & Servidores", "Laptops, Desktops, Mini PCs y Servidores"),
        Categoria("CAT-03", "Periféricos", "Monitores, Teclados, Mouses y Webcams"),
        Categoria("CAT-04", "Almacenamiento TI", "Discos SSD, HDD Enterprise y memorias RAM"),
        Categoria("CAT-05", "Insumos & Cableado", "Cables UTP, Conectores, Patch Panels y UPS")
    )

    private val productosPredeterminados = listOf(
        Producto("SKU-TEL-101", "Router Gigabit Dual-Band AC1200", "Router Cisco empresarial para redes PYME", "CAT-01", "Redes & Telecom", "Cisco", 15, 5, "Bodega Redes - Pasillo A", "7891000101", 89990L),
        Producto("SKU-TEL-102", "Switch Gestionable 24p PoE+", "Switch TP-Link L2+ Gigabit con PoE+", "CAT-01", "Redes & Telecom", "TP-Link", 3, 5, "Bodega Redes - Pasillo A", "7891000102", 249990L),
        Producto("SKU-TEL-103", "Access Point WiFi 6 Mesh AX1800", "Punto de acceso empresarial Ubiquiti WiFi 6", "CAT-01", "Redes & Telecom", "Ubiquiti", 12, 4, "Bodega Redes - Pasillo B", "7891000103", 159990L),
        Producto("SKU-TEL-104", "Firewall de Red FortiGate 60F", "Appliance de seguridad perimetral Fortinet 10Gbps", "CAT-01", "Redes & Telecom", "Fortinet", 2, 3, "Bodega Redes - Gabinete C", "7891000104", 689990L),
        Producto("SKU-CMP-201", "Laptop ThinkPad E14 Gen 4 Core i7", "Laptop empresarial 16GB RAM, 512GB SSD NVMe", "CAT-02", "Cómputo & Servidores", "Lenovo", 8, 3, "Bodega Cómputo - Estante 2", "7891000201", 899990L),
        Producto("SKU-CMP-202", "Mini PC Edge IoT Core i5", "Computador compacto Dell OptiPlex Micro 16GB", "CAT-02", "Cómputo & Servidores", "Dell", 2, 4, "Bodega Cómputo - Estante 1", "7891000202", 549990L),
        Producto("SKU-CMP-203", "Servidor Rack 1U PowerEdge R350", "Servidor Dell Intel Xeon 32GB RAM RAID 1", "CAT-02", "Cómputo & Servidores", "Dell", 3, 2, "Bodega Cómputo - Zona Servidores", "7891000203", 1899990L),
        Producto("SKU-PER-301", "Monitor Empresarial 27\" FHD IPS", "Monitor LG 75Hz Ergonómico HDMI/DP", "CAT-03", "Periféricos", "LG", 12, 4, "Bodega Accesorios - Nivel 3", "7891000301", 189990L),
        Producto("SKU-PER-302", "Kit Teclado + Mouse Inalámbrico MK270", "Combo inalámbrico con receptor USB unificador", "CAT-03", "Periféricos", "Logitech", 22, 10, "Bodega Accesorios - Nivel 1", "7891000302", 34990L),
        Producto("SKU-ALM-401", "SSD NVMe M.2 1TB Kingston KC3000", "Unidad de estado sólido PCIe 4.0 7000MB/s", "CAT-04", "Almacenamiento TI", "Kingston", 4, 8, "Bodega Componentes - Caja B", "7891000401", 94990L),
        Producto("SKU-ALM-402", "Memoria RAM DDR4 16GB 3200MHz ECC", "Módulo de RAM empresarial para servidores", "CAT-04", "Almacenamiento TI", "Crucial", 30, 10, "Bodega Componentes - Caja A", "7891000402", 69990L),
        Producto("SKU-INS-501", "Bobina Cable UTP Cat6 305m Exterior", "Cable de red Furukawa 100% Cobre Cat6", "CAT-05", "Insumos & Cableado", "Furukawa", 6, 5, "Bodega Insumos - Rack C", "7891000501", 139990L),
        Producto("SKU-INS-502", "Conectores RJ45 Cat6 (Caja 100u)", "Plug modular blindado RJ45 para parcheo", "CAT-05", "Insumos & Cableado", "AMP", 1, 5, "Bodega Insumos - Gabinete 4", "7891000502", 24990L)
    )

    private val movimientosPredeterminados = listOf(
        MovimientoInventario("MOV-001", "SKU-TEL-101", "Router Gigabit Dual-Band AC1200", TipoMovimiento.ENTRADA, 20, "USR-001", "Carlos Bodega", Rol.BODEGA, "05-10-2026 09:15", "Carga inicial de mercancía recibida de proveedor"),
        MovimientoInventario("MOV-002", "SKU-TEL-101", "Router Gigabit Dual-Band AC1200", TipoMovimiento.SALIDA, 5, "USR-001", "Carlos Bodega", Rol.BODEGA, "06-10-2026 14:30", "Despacho para instalación de cliente corporativo"),
        MovimientoInventario("MOV-003", "SKU-TEL-102", "Switch Gestionable 24p PoE+", TipoMovimiento.SALIDA, 7, "USR-001", "Carlos Bodega", Rol.BODEGA, "07-10-2026 11:00", "Despacho a sucursal Alameda"),
        MovimientoInventario("MOV-004", "SKU-ALM-401", "SSD NVMe M.2 1TB Kingston KC3000", TipoMovimiento.SALIDA, 6, "USR-001", "Carlos Bodega", Rol.BODEGA, "08-10-2026 16:45", "Asignación para mantenimiento de laboratorio")
    )

    private val _productos = MutableStateFlow<List<Producto>>(productosPredeterminados)
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    private val _movimientos = MutableStateFlow<List<MovimientoInventario>>(movimientosPredeterminados)
    val movimientos: StateFlow<List<MovimientoInventario>> = _movimientos.asStateFlow()

    private val _categorias = MutableStateFlow<List<Categoria>>(categoriasPredeterminadas)
    val categorias: StateFlow<List<Categoria>> = _categorias.asStateFlow()

    private val _usuarios = MutableStateFlow<List<Usuario>>(usuariosPredeterminados)
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    private val _conectadoBackend = MutableStateFlow(false)
    val conectadoBackend: StateFlow<Boolean> = _conectadoBackend.asStateFlow()

    private val _indicadoresClp = MutableStateFlow<IndicadoresEconomicosClp?>(null)
    val indicadoresClp: StateFlow<IndicadoresEconomicosClp?> = _indicadoresClp.asStateFlow()

    private val _errorIndicadores = MutableStateFlow<String?>(null)
    val errorIndicadores: StateFlow<String?> = _errorIndicadores.asStateFlow()

    private val formatoFecha = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault())

    /**
     * Sincroniza productos, categorías, movimientos y usuarios desde los microservicios Spring Boot + MySQL.
     * Retorna true si al menos ms-inventario respondió correctamente.
     */
    suspend fun sincronizarConServidorRemoto(): Boolean {
        var conectado = false
        try {
            val resProds = inventarioApi.obtenerProductos()
            if (resProds.isSuccessful) {
                conectado = true
                resProds.body()?.let { if (it.isNotEmpty()) _productos.value = it }
            }

            val resCats = inventarioApi.obtenerCategorias()
            if (resCats.isSuccessful) {
                resCats.body()?.let { if (it.isNotEmpty()) _categorias.value = it }
            }

            val resMovs = inventarioApi.obtenerMovimientos()
            if (resMovs.isSuccessful) {
                resMovs.body()?.let { _movimientos.value = it }
            }
        } catch (_: Exception) {
            conectado = false
        }

        try {
            val resUsuarios = usuariosApi.obtenerUsuarios()
            if (resUsuarios.isSuccessful) {
                resUsuarios.body()?.let { if (it.isNotEmpty()) _usuarios.value = it }
            }
        } catch (_: Exception) {
            // Mantiene respaldo local de usuarios si ms-usuarios no está disponible
        }

        _conectadoBackend.value = conectado
        return conectado
    }

    /**
     * Consume la API externa https://mindicador.cl/api (UF, UTM, IPC en pesos chilenos CLP)
     * de forma completamente aislada de los microservicios propios.
     */
    suspend fun cargarIndicadoresClp(): Result<IndicadoresEconomicosClp> {
        return try {
            val respuesta = indicadoresApi.obtenerIndicadoresClp()
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo != null && cuerpo.uf != null && cuerpo.utm != null) {
                val fechaLimpia = cuerpo.fecha.take(10).ifBlank { formatoFecha.format(Date()) }
                val indicadores = IndicadoresEconomicosClp(
                    valorUfClp = cuerpo.uf.valor,
                    valorUtmClp = cuerpo.utm.valor,
                    ipcPorcentaje = cuerpo.ipc?.valor ?: 0.0,
                    fechaActualizacion = fechaLimpia
                )
                _indicadoresClp.value = indicadores
                _errorIndicadores.value = null
                Result.success(indicadores)
            } else {
                val msg = "No se pudieron obtener los indicadores CLP (HTTP ${respuesta.code()})"
                _errorIndicadores.value = msg
                Result.failure(IllegalStateException(msg))
            }
        } catch (e: Exception) {
            val msg = "Sin conexión con mindicador.cl"
            _errorIndicadores.value = msg
            Result.failure(e)
        }
    }

    /**
     * Autenticación local (usada como respaldo cuando ms-usuarios no está alcanzable).
     */
    fun autenticar(usuarioOCorreoInput: String, claveInput: String): Result<Usuario> {
        val entradaLimpia = usuarioOCorreoInput.trim()
        val usuarioEncontrado = _usuarios.value.find { user ->
            user.usuario.equals(entradaLimpia, ignoreCase = true) ||
                user.correo.equals(entradaLimpia, ignoreCase = true)
        }

        return when {
            usuarioEncontrado == null -> Result.failure(IllegalArgumentException("El usuario o correo ingresado no existe."))
            usuarioEncontrado.clave != claveInput -> Result.failure(IllegalArgumentException("Contraseña incorrecta. Intente nuevamente."))
            else -> Result.success(usuarioEncontrado)
        }
    }

    /**
     * Autentica contra ms-usuarios (POST /api/v1/auth/login).
     * Si el microservicio está fuera de línea, recurre al respaldo local.
     */
    suspend fun autenticarRemoto(usuarioOCorreoInput: String, claveInput: String): Result<Usuario> {
        return try {
            val response = usuariosApi.login(LoginRequest(usuarioOCorreoInput.trim(), claveInput))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else if (response.code() == 401 || response.code() == 400) {
                Result.failure(IllegalArgumentException("Usuario o contraseña incorrectos."))
            } else {
                autenticar(usuarioOCorreoInput, claveInput)
            }
        } catch (_: Exception) {
            autenticar(usuarioOCorreoInput, claveInput)
        }
    }

    /**
     * Registra un movimiento de inventario, actualiza el stock local y sincroniza con ms-inventario (POST /api/v1/movimientos).
     */
    suspend fun registrarMovimiento(
        sku: String,
        tipo: TipoMovimiento,
        cantidad: Int,
        usuario: Usuario,
        nota: String
    ): Result<MovimientoInventario> {
        if (cantidad <= 0) {
            return Result.failure(IllegalArgumentException("La cantidad debe ser mayor a 0"))
        }

        val listaActual = _productos.value
        val indiceProducto = listaActual.indexOfFirst { it.sku.equals(sku, ignoreCase = true) }
        if (indiceProducto == -1) {
            return Result.failure(NoSuchElementException("Producto no encontrado con SKU: $sku"))
        }

        val productoObjetivo = listaActual[indiceProducto]
        val nuevaCantidad = when (tipo) {
            TipoMovimiento.ENTRADA -> productoObjetivo.cantidadDisponible + cantidad
            TipoMovimiento.SALIDA -> {
                if (productoObjetivo.cantidadDisponible < cantidad) {
                    return Result.failure(
                        IllegalStateException(
                            "Stock insuficiente. Stock actual: ${productoObjetivo.cantidadDisponible}, solicitado: $cantidad"
                        )
                    )
                }
                productoObjetivo.cantidadDisponible - cantidad
            }
            TipoMovimiento.AJUSTE -> cantidad
        }

        val nuevoMovimiento = MovimientoInventario(
            id = "MOV-" + UUID.randomUUID().toString().take(6).uppercase(),
            sku = productoObjetivo.sku,
            nombreProducto = productoObjetivo.nombre,
            tipo = tipo,
            cantidad = cantidad,
            usuarioId = usuario.id,
            nombreUsuario = usuario.nombre,
            rolUsuario = usuario.rol,
            fechaHoraFormateada = formatoFecha.format(Date()),
            notaReferencia = nota.ifBlank { "Sin observación especificada" }
        )

        var movimientoPersistido = nuevoMovimiento
        try {
            val res = inventarioApi.registrarMovimiento(nuevoMovimiento)
            if (res.isSuccessful) {
                _conectadoBackend.value = true
                res.body()?.let { movimientoPersistido = it }
            } else if (res.code() in 400..499) {
                return Result.failure(IllegalStateException("El servidor rechazó el movimiento (HTTP ${res.code()})"))
            }
        } catch (_: Exception) {
            // Respaldo local si el microservicio está temporalmente offline
            _conectadoBackend.value = false
        }

        val productoActualizado = productoObjetivo.copy(cantidadDisponible = nuevaCantidad)
        val productosActualizados = listaActual.toMutableList().apply {
            set(indiceProducto, productoActualizado)
        }
        _productos.value = productosActualizados
        _movimientos.value = listOf(movimientoPersistido) + _movimientos.value

        return Result.success(movimientoPersistido)
    }

    /**
     * Crea un nuevo producto (POST /api/v1/productos) y actualiza el estado local.
     */
    suspend fun agregarProducto(producto: Producto): Result<Producto> {
        val listaActual = _productos.value
        if (listaActual.any { it.sku.equals(producto.sku, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Ya existe un producto registrado con el SKU: ${producto.sku}"))
        }

        var productoGuardado = producto
        try {
            val res = inventarioApi.agregarProducto(producto)
            if (res.isSuccessful) {
                _conectadoBackend.value = true
                res.body()?.let { productoGuardado = it }
            } else if (res.code() == 409) {
                return Result.failure(IllegalArgumentException("Ya existe un producto en el servidor con SKU: ${producto.sku}"))
            } else if (res.code() in 400..499) {
                return Result.failure(IllegalArgumentException("Datos inválidos para crear producto (HTTP ${res.code()})"))
            }
        } catch (_: Exception) {
            // Mantiene el alta local si el servidor no está activo
            _conectadoBackend.value = false
        }

        _productos.value = listOf(productoGuardado) + listaActual
        return Result.success(productoGuardado)
    }

    /**
     * Actualiza un producto existente (PUT /api/v1/productos/{sku}) y sincroniza el estado local.
     */
    suspend fun actualizarProducto(producto: Producto): Result<Producto> {
        val listaActual = _productos.value
        val indice = listaActual.indexOfFirst { it.sku.equals(producto.sku, ignoreCase = true) }
        if (indice == -1) {
            return Result.failure(NoSuchElementException("No se encontró el producto con SKU: ${producto.sku}"))
        }

        var productoActualizado = producto
        try {
            val res = inventarioApi.actualizarProducto(producto.sku, producto)
            if (res.isSuccessful) {
                _conectadoBackend.value = true
                res.body()?.let { productoActualizado = it }
            } else if (res.code() in 400..499) {
                return Result.failure(IllegalArgumentException("No se pudo actualizar en el servidor (HTTP ${res.code()})"))
            }
        } catch (_: Exception) {
            // Mantiene actualización local si el servidor está offline
            _conectadoBackend.value = false
        }

        val nuevaLista = listaActual.toMutableList().apply { set(indice, productoActualizado) }
        _productos.value = nuevaLista
        return Result.success(productoActualizado)
    }

    /**
     * Elimina un producto por su SKU (DELETE /api/v1/productos/{sku}) y actualiza el estado local.
     */
    suspend fun eliminarProducto(sku: String): Result<Unit> {
        val listaActual = _productos.value
        val nuevaLista = listaActual.filterNot { it.sku.equals(sku, ignoreCase = true) }
        if (nuevaLista.size == listaActual.size) {
            return Result.failure(NoSuchElementException("No se encontró el producto con SKU: $sku"))
        }

        try {
            val res = inventarioApi.eliminarProducto(sku)
            if (res.isSuccessful) {
                _conectadoBackend.value = true
            } else if (res.code() == 404) {
                return Result.failure(NoSuchElementException("El producto $sku ya no existe en el servidor"))
            }
        } catch (_: Exception) {
            // Mantiene eliminación local si el servidor está offline
            _conectadoBackend.value = false
        }

        _productos.value = nuevaLista
        return Result.success(Unit)
    }

    fun restablecerDatosPredeterminados() {
        _productos.value = productosPredeterminados
        _movimientos.value = movimientosPredeterminados
        _categorias.value = categoriasPredeterminadas
        _usuarios.value = usuariosPredeterminados
    }
}
