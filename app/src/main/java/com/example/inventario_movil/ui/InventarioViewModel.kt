package com.example.inventario_movil.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventario_movil.data.model.Categoria
import com.example.inventario_movil.data.model.IndicadoresEconomicosClp
import com.example.inventario_movil.data.model.MovimientoInventario
import com.example.inventario_movil.data.model.Producto
import com.example.inventario_movil.data.model.TipoMovimiento
import com.example.inventario_movil.data.model.Usuario
import com.example.inventario_movil.data.repository.RepositorioInventario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FiltroLimiteMovimiento(val nombreMostrar: String) {
    NINGUNO("Todos los productos"),
    ULTIMAS_10_ENTRADAS("Últimas 10 Adquisiciones"),
    ULTIMAS_20_ENTRADAS("Últimas 20 Adquisiciones"),
    ULTIMAS_10_SALIDAS("Últimas 10 Ventas"),
    ULTIMAS_20_SALIDAS("Últimas 20 Ventas")
}

data class EstadoUiInventario(
    val productos: List<Producto> = emptyList(),
    val productosFiltrados: List<Producto> = emptyList(),
    val productosBajoStock: List<Producto> = emptyList(),
    val conteoBajoStock: Int = 0,
    val categorias: List<Categoria> = emptyList(),
    val movimientos: List<MovimientoInventario> = emptyList(),
    val usuarios: List<Usuario> = emptyList(),
    val usuarioActual: Usuario? = null,
    val estaAutenticado: Boolean = false,
    val errorLogin: String? = null,
    val busquedaQuery: String = "",
    val categoriaSeleccionadaId: String? = null,
    val filtroMovimientoSeleccionado: FiltroLimiteMovimiento = FiltroLimiteMovimiento.NINGUNO,
    val mensajeUsuario: String? = null,
    val estaCargando: Boolean = false,
    val conectadoBackend: Boolean = false,
    val indicadoresClp: IndicadoresEconomicosClp? = null,
    val cargandoIndicadores: Boolean = false,
    val errorIndicadores: String? = null
)

class InventarioViewModel(
    private val repositorio: RepositorioInventario = RepositorioInventario(),
    cargarAlIniciar: Boolean = true
) : ViewModel() {

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _estaAutenticado = MutableStateFlow(false)
    val estaAutenticado: StateFlow<Boolean> = _estaAutenticado.asStateFlow()

    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin: StateFlow<String?> = _errorLogin.asStateFlow()

    private val _busquedaQuery = MutableStateFlow("")
    val busquedaQuery: StateFlow<String> = _busquedaQuery.asStateFlow()

    private val _categoriaSeleccionadaId = MutableStateFlow<String?>(null)
    val categoriaSeleccionadaId: StateFlow<String?> = _categoriaSeleccionadaId.asStateFlow()

    private val _filtroMovimiento = MutableStateFlow(FiltroLimiteMovimiento.NINGUNO)
    val filtroMovimiento: StateFlow<FiltroLimiteMovimiento> = _filtroMovimiento.asStateFlow()

    private val _mensajeUsuario = MutableStateFlow<String?>(null)
    val mensajeUsuario: StateFlow<String?> = _mensajeUsuario.asStateFlow()

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    private val _cargandoIndicadores = MutableStateFlow(false)
    val cargandoIndicadores: StateFlow<Boolean> = _cargandoIndicadores.asStateFlow()

    init {
        if (cargarAlIniciar) {
            recargarDatos()
            recargarIndicadoresClp()
        }
    }

    private val flujoDatos = combine(
        repositorio.productos,
        repositorio.categorias,
        repositorio.movimientos,
        repositorio.usuarios,
        _usuarioActual
    ) { productos, categorias, movimientos, usuarios, usuarioActual ->
        CapturaDatos(productos, categorias, movimientos, usuarios, usuarioActual)
    }

    private val flujoFiltros = combine(
        _busquedaQuery,
        _categoriaSeleccionadaId,
        _filtroMovimiento,
        _mensajeUsuario
    ) { query, categoryId, filtroMov, message ->
        CapturaFiltros(query, categoryId, filtroMov, message)
    }

    private val flujoAuthYRed = combine(
        _estaAutenticado,
        _errorLogin,
        _estaCargando,
        repositorio.conectadoBackend
    ) { isAuth, loginErr, cargando, conectado ->
        CapturaAuthYRed(isAuth, loginErr, cargando, conectado)
    }

    private val flujoIndicadores = combine(
        repositorio.indicadoresClp,
        _cargandoIndicadores,
        repositorio.errorIndicadores
    ) { indicadores, cargandoInd, errorInd ->
        CapturaIndicadores(indicadores, cargandoInd, errorInd)
    }

    val uiState: StateFlow<EstadoUiInventario> = combine(
        flujoDatos,
        flujoFiltros,
        flujoAuthYRed,
        flujoIndicadores
    ) { datos, filtro, authRed, ind ->
        val skusPermitidos: Set<String>? = when (filtro.filtroMov) {
            FiltroLimiteMovimiento.NINGUNO -> null
            FiltroLimiteMovimiento.ULTIMAS_10_ENTRADAS -> datos.movimientos
                .filter { it.tipo == TipoMovimiento.ENTRADA }
                .take(10)
                .map { it.sku }
                .toSet()
            FiltroLimiteMovimiento.ULTIMAS_20_ENTRADAS -> datos.movimientos
                .filter { it.tipo == TipoMovimiento.ENTRADA }
                .take(20)
                .map { it.sku }
                .toSet()
            FiltroLimiteMovimiento.ULTIMAS_10_SALIDAS -> datos.movimientos
                .filter { it.tipo == TipoMovimiento.SALIDA }
                .take(10)
                .map { it.sku }
                .toSet()
            FiltroLimiteMovimiento.ULTIMAS_20_SALIDAS -> datos.movimientos
                .filter { it.tipo == TipoMovimiento.SALIDA }
                .take(20)
                .map { it.sku }
                .toSet()
        }

        val filtrados = datos.productos.filter { producto ->
            val coincideQuery = filtro.query.isBlank() ||
                producto.nombre.contains(filtro.query, ignoreCase = true) ||
                producto.sku.contains(filtro.query, ignoreCase = true) ||
                producto.marca.contains(filtro.query, ignoreCase = true) ||
                producto.codigoBarras.contains(filtro.query, ignoreCase = true)

            val coincideCategoria = filtro.categoryId == null || producto.categoriaId == filtro.categoryId
            val coincideMovimiento = skusPermitidos == null || skusPermitidos.contains(producto.sku)
            coincideQuery && coincideCategoria && coincideMovimiento
        }

        val bajoStock = datos.productos.filter { it.esBajoStock }

        EstadoUiInventario(
            productos = datos.productos,
            productosFiltrados = filtrados,
            productosBajoStock = bajoStock,
            conteoBajoStock = bajoStock.size,
            categorias = datos.categorias,
            movimientos = datos.movimientos,
            usuarios = datos.usuarios,
            usuarioActual = datos.usuarioActual,
            estaAutenticado = authRed.isAuth,
            errorLogin = authRed.loginErr,
            busquedaQuery = filtro.query,
            categoriaSeleccionadaId = filtro.categoryId,
            filtroMovimientoSeleccionado = filtro.filtroMov,
            mensajeUsuario = filtro.message,
            estaCargando = authRed.cargando,
            conectadoBackend = authRed.conectadoBackend,
            indicadoresClp = ind.indicadores,
            cargandoIndicadores = ind.cargando,
            errorIndicadores = ind.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EstadoUiInventario()
    )

    fun recargarDatos() {
        viewModelScope.launch {
            _estaCargando.value = true
            repositorio.sincronizarConServidorRemoto()
            _estaCargando.value = false
        }
    }

    fun recargarIndicadoresClp() {
        viewModelScope.launch {
            _cargandoIndicadores.value = true
            repositorio.cargarIndicadoresClp()
            _cargandoIndicadores.value = false
        }
    }

    fun iniciarSesion(usuarioOCorreo: String, claveInput: String, alExito: () -> Unit) {
        _errorLogin.value = null
        viewModelScope.launch {
            _estaCargando.value = true
            val resultado = repositorio.autenticarRemoto(usuarioOCorreo, claveInput)
            _estaCargando.value = false
            resultado.fold(
                onSuccess = { usuario ->
                    _usuarioActual.value = usuario
                    _estaAutenticado.value = true
                    _errorLogin.value = null
                    _mensajeUsuario.value = "¡Bienvenido, ${usuario.nombre}! (${usuario.rol.nombreMostrar})"
                    alExito()
                },
                onFailure = { error ->
                    _errorLogin.value = error.message ?: "Credenciales incorrectas"
                }
            )
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
        _estaAutenticado.value = false
        _errorLogin.value = null
        _busquedaQuery.value = ""
        _categoriaSeleccionadaId.value = null
        _filtroMovimiento.value = FiltroLimiteMovimiento.NINGUNO
        _mensajeUsuario.value = "Sesión cerrada correctamente"
    }

    fun cambiarBusquedaQuery(query: String) {
        _busquedaQuery.value = query
    }

    fun seleccionarCategoria(categoriaId: String?) {
        _categoriaSeleccionadaId.value = if (_categoriaSeleccionadaId.value == categoriaId) null else categoriaId
    }

    fun seleccionarFiltroMovimiento(filtro: FiltroLimiteMovimiento) {
        _filtroMovimiento.value = if (_filtroMovimiento.value == filtro) FiltroLimiteMovimiento.NINGUNO else filtro
    }

    fun registrarMovimiento(
        sku: String,
        tipo: TipoMovimiento,
        cantidad: Int,
        nota: String,
        alExito: () -> Unit
    ) {
        val usuarioActivo = _usuarioActual.value ?: return
        viewModelScope.launch {
            _estaCargando.value = true
            val resultado = repositorio.registrarMovimiento(sku, tipo, cantidad, usuarioActivo, nota)
            _estaCargando.value = false

            resultado.fold(
                onSuccess = {
                    val textoAccion = when (tipo) {
                        TipoMovimiento.ENTRADA -> "Entrada registrada"
                        TipoMovimiento.SALIDA -> "Salida registrada"
                        TipoMovimiento.AJUSTE -> "Ajuste guardado"
                    }
                    val destino = if (repositorio.conectadoBackend.value) "en MySQL" else "(solo local - backend offline)"
                    _mensajeUsuario.value = "¡Éxito! $textoAccion para SKU $sku $destino"
                    alExito()
                },
                onFailure = { error ->
                    _mensajeUsuario.value = error.message ?: "Error al registrar movimiento"
                }
            )
        }
    }

    fun restablecerDatos() {
        repositorio.restablecerDatosPredeterminados()
        _busquedaQuery.value = ""
        _categoriaSeleccionadaId.value = null
        _filtroMovimiento.value = FiltroLimiteMovimiento.NINGUNO
        _mensajeUsuario.value = "Dataset de prueba restaurado con éxito"
    }

    fun agregarProducto(
        sku: String,
        nombre: String,
        descripcion: String,
        categoriaId: String,
        marca: String,
        cantidadInicial: Int,
        stockMinimo: Int,
        ubicacion: String,
        codigoBarras: String,
        precioClp: Long = 0L,
        alExito: () -> Unit
    ) {
        val categoria = repositorio.categorias.value.find { it.id == categoriaId }
        val nombreCat = categoria?.nombre ?: "General"
        val nuevoProducto = Producto(
            sku = sku.trim().uppercase(),
            nombre = nombre.trim(),
            descripcion = descripcion.trim(),
            categoriaId = categoriaId,
            nombreCategoria = nombreCat,
            marca = marca.trim(),
            cantidadDisponible = cantidadInicial,
            stockMinimo = stockMinimo,
            ubicacion = ubicacion.trim(),
            codigoBarras = codigoBarras.trim(),
            precioClp = precioClp
        )
        viewModelScope.launch {
            _estaCargando.value = true
            val resultado = repositorio.agregarProducto(nuevoProducto)
            _estaCargando.value = false
            resultado.fold(
                onSuccess = {
                    val destino = if (repositorio.conectadoBackend.value) "en MySQL" else "(solo local - backend offline)"
                    _mensajeUsuario.value = "¡Producto agregado ${nuevoProducto.sku} $destino!"
                    alExito()
                },
                onFailure = { error ->
                    _mensajeUsuario.value = error.message ?: "Error al agregar el producto"
                }
            )
        }
    }

    fun editarProducto(
        sku: String,
        nombre: String,
        descripcion: String,
        categoriaId: String,
        marca: String,
        cantidadDisponible: Int,
        stockMinimo: Int,
        ubicacion: String,
        codigoBarras: String,
        precioClp: Long = 0L,
        alExito: () -> Unit
    ) {
        val categoria = repositorio.categorias.value.find { it.id == categoriaId }
        val nombreCat = categoria?.nombre ?: "General"
        val productoEditado = Producto(
            sku = sku.trim().uppercase(),
            nombre = nombre.trim(),
            descripcion = descripcion.trim(),
            categoriaId = categoriaId,
            nombreCategoria = nombreCat,
            marca = marca.trim(),
            cantidadDisponible = cantidadDisponible,
            stockMinimo = stockMinimo,
            ubicacion = ubicacion.trim(),
            codigoBarras = codigoBarras.trim(),
            precioClp = precioClp
        )
        viewModelScope.launch {
            _estaCargando.value = true
            val resultado = repositorio.actualizarProducto(productoEditado)
            _estaCargando.value = false
            resultado.fold(
                onSuccess = {
                    _mensajeUsuario.value = "Producto ${productoEditado.sku} actualizado correctamente"
                    alExito()
                },
                onFailure = { error ->
                    _mensajeUsuario.value = error.message ?: "Error al actualizar el producto"
                }
            )
        }
    }

    fun eliminarProducto(sku: String, alExito: () -> Unit) {
        viewModelScope.launch {
            _estaCargando.value = true
            val resultado = repositorio.eliminarProducto(sku)
            _estaCargando.value = false
            resultado.fold(
                onSuccess = {
                    _mensajeUsuario.value = "Producto $sku eliminado correctamente"
                    alExito()
                },
                onFailure = { error ->
                    _mensajeUsuario.value = error.message ?: "Error al eliminar el producto"
                }
            )
        }
    }

    fun limpiarMensajeUsuario() {
        _mensajeUsuario.value = null
    }

    fun limpiarErrorLogin() {
        _errorLogin.value = null
    }

    fun obtenerProductoPorSku(sku: String): Producto? {
        return repositorio.productos.value.find { it.sku.equals(sku, ignoreCase = true) }
    }

    private data class CapturaDatos(
        val productos: List<Producto>,
        val categorias: List<Categoria>,
        val movimientos: List<MovimientoInventario>,
        val usuarios: List<Usuario>,
        val usuarioActual: Usuario?
    )

    private data class CapturaFiltros(
        val query: String,
        val categoryId: String?,
        val filtroMov: FiltroLimiteMovimiento,
        val message: String?
    )

    private data class CapturaAuthYRed(
        val isAuth: Boolean,
        val loginErr: String?,
        val cargando: Boolean,
        val conectadoBackend: Boolean
    )

    private data class CapturaIndicadores(
        val indicadores: IndicadoresEconomicosClp?,
        val cargando: Boolean,
        val error: String?
    )
}
