package com.example.inventario_movil.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.inventario_movil.data.model.Producto
import com.example.inventario_movil.data.model.Rol
import com.example.inventario_movil.data.model.TipoMovimiento
import com.example.inventario_movil.ui.EstadoUiInventario
import com.example.inventario_movil.ui.FiltroLimiteMovimiento
import com.example.inventario_movil.ui.InventarioViewModel
import com.example.inventario_movil.ui.screens.PantallaAlertasBajoStock
import com.example.inventario_movil.ui.screens.PantallaCatalogo
import com.example.inventario_movil.ui.screens.PantallaDetalleProducto
import com.example.inventario_movil.ui.screens.PantallaHistorialMovimientos
import com.example.inventario_movil.ui.screens.PantallaLogin
import com.example.inventario_movil.ui.screens.PantallaPanelAdmin
import com.example.inventario_movil.ui.screens.PantallaRegistrarMovimiento

@Composable
fun NavegacionPrincipal(
    viewModel: InventarioViewModel = viewModel()
) {
    val estadoUi by viewModel.uiState.collectAsState()

    NavegacionPrincipalContent(
        estadoUi = estadoUi,
        alLimpiarMensajeUsuario = { viewModel.limpiarMensajeUsuario() },
        alCerrarSesion = { viewModel.cerrarSesion() },
        alIniciarSesion = { usuario, clave, alExito ->
            viewModel.iniciarSesion(usuario, clave, alExito)
        },
        alLimpiarErrorLogin = { viewModel.limpiarErrorLogin() },
        alCambiarBusqueda = { viewModel.cambiarBusquedaQuery(it) },
        alSeleccionarCategoria = { viewModel.seleccionarCategoria(it) },
        alSeleccionarFiltroMovimiento = { viewModel.seleccionarFiltroMovimiento(it) },
        alObtenerProductoPorSku = { viewModel.obtenerProductoPorSku(it) },
        alRegistrarMovimiento = { sku, tipo, cantidad, nota, alExito ->
            viewModel.registrarMovimiento(sku, tipo, cantidad, nota, alExito)
        },
        alRestablecerDatos = { viewModel.restablecerDatos() },
        alSincronizarBackend = {
            viewModel.recargarDatos()
            viewModel.recargarIndicadoresClp()
        },
        alRecargarIndicadores = { viewModel.recargarIndicadoresClp() },
        alAgregarProducto = { sku, nombre, desc, catId, marca, cant, min, ubicacion, barras, precioClp, alExito ->
            viewModel.agregarProducto(sku, nombre, desc, catId, marca, cant, min, ubicacion, barras, precioClp, alExito)
        },
        alEditarProducto = { sku, nombre, desc, catId, marca, cant, min, ubicacion, barras, precioClp, alExito ->
            viewModel.editarProducto(sku, nombre, desc, catId, marca, cant, min, ubicacion, barras, precioClp, alExito)
        },
        alEliminarProducto = { sku, alExito ->
            viewModel.eliminarProducto(sku, alExito)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavegacionPrincipalContent(
    estadoUi: EstadoUiInventario,
    alLimpiarMensajeUsuario: () -> Unit = {},
    alCerrarSesion: () -> Unit = {},
    alIniciarSesion: (String, String, () -> Unit) -> Unit = { _, _, _ -> },
    alLimpiarErrorLogin: () -> Unit = {},
    alCambiarBusqueda: (String) -> Unit = {},
    alSeleccionarCategoria: (String?) -> Unit = {},
    alSeleccionarFiltroMovimiento: (FiltroLimiteMovimiento) -> Unit = {},
    alObtenerProductoPorSku: (String) -> Producto? = { null },
    alRegistrarMovimiento: (String, TipoMovimiento, Int, String, () -> Unit) -> Unit = { _, _, _, _, _ -> },
    alRestablecerDatos: () -> Unit = {},
    alSincronizarBackend: () -> Unit = {},
    alRecargarIndicadores: () -> Unit = {},
    alAgregarProducto: (String, String, String, String, String, Int, Int, String, String, Long, () -> Unit) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    alEditarProducto: (String, String, String, String, String, Int, Int, String, String, Long, () -> Unit) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    alEliminarProducto: (String, () -> Unit) -> Unit = { _, _ -> }
) {
    val controladorNavegacion = rememberNavController()
    val estadoSnackbar = remember { SnackbarHostState() }

    LaunchedEffect(estadoUi.mensajeUsuario) {
        estadoUi.mensajeUsuario?.let { mensaje ->
            estadoSnackbar.showSnackbar(mensaje)
            alLimpiarMensajeUsuario()
        }
    }

    val entradaBackStack by controladorNavegacion.currentBackStackEntryAsState()
    val rutaActual = entradaBackStack?.destination?.route
    val esRutaLogin = rutaActual == PantallaRoute.Login.ruta || !estadoUi.estaAutenticado

    val itemsNavegacionVisibles = remember(estadoUi.usuarioActual?.rol) {
        pantallasNavegacionInferior.filter { pantalla ->
            when (pantalla) {
                PantallaRoute.PanelAdmin -> estadoUi.usuarioActual?.rol == Rol.ADMIN
                else -> true
            }
        }
    }

    Scaffold(
        topBar = {
            if (!esRutaLogin) {
                Column {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${estadoUi.usuarioActual?.nombre ?: "Usuario"} • ${estadoUi.usuarioActual?.rol?.nombreMostrar ?: ""}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = alSincronizarBackend) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = "Sincronizar con servidor"
                                )
                            }
                            IconButton(onClick = {
                                alCerrarSesion()
                                controladorNavegacion.navigate(PantallaRoute.Login.ruta) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = "Cerrar Sesión"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    )
                    if (estadoUi.estaCargando) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        bottomBar = {
            if (!esRutaLogin) {
                NavigationBar {
                    itemsNavegacionVisibles.forEach { pantalla ->
                        val estaSeleccionado = rutaActual == pantalla.ruta
                        NavigationBarItem(
                            selected = estaSeleccionado,
                            onClick = {
                                controladorNavegacion.navigate(pantalla.ruta) {
                                    popUpTo(controladorNavegacion.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if (pantalla == PantallaRoute.AlertasBajoStock && estadoUi.conteoBajoStock > 0) {
                                    BadgedBox(badge = { Badge { Text("${estadoUi.conteoBajoStock}") } }) {
                                        pantalla.icono?.let { Icon(it, contentDescription = pantalla.titulo) }
                                    }
                                } else {
                                    pantalla.icono?.let { Icon(it, contentDescription = pantalla.titulo) }
                                }
                            },
                            label = { pantalla.titulo?.let { Text(it) } }
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(estadoSnackbar) }
    ) { rellenoInterior ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(rellenoInterior)
        ) {
            NavHost(
                navController = controladorNavegacion,
                startDestination = if (estadoUi.estaAutenticado) PantallaRoute.Catalogo.ruta else PantallaRoute.Login.ruta
            ) {
                composable(PantallaRoute.Login.ruta) {
                    PantallaLogin(
                        usuarios = estadoUi.usuarios,
                        errorLogin = estadoUi.errorLogin,
                        alIniciarSesion = { usuario, clave ->
                            alIniciarSesion(usuario, clave) {
                                controladorNavegacion.navigate(PantallaRoute.Catalogo.ruta) {
                                    popUpTo(PantallaRoute.Login.ruta) { inclusive = true }
                                }
                            }
                        },
                        alLimpiarError = alLimpiarErrorLogin
                    )
                }

                composable(PantallaRoute.Catalogo.ruta) {
                    PantallaCatalogo(
                        productos = estadoUi.productosFiltrados,
                        categorias = estadoUi.categorias,
                        busquedaQuery = estadoUi.busquedaQuery,
                        categoriaSeleccionadaId = estadoUi.categoriaSeleccionadaId,
                        filtroMovimientoSeleccionado = estadoUi.filtroMovimientoSeleccionado,
                        usuarioActual = estadoUi.usuarioActual,
                        indicadoresClp = estadoUi.indicadoresClp,
                        cargandoIndicadores = estadoUi.cargandoIndicadores,
                        errorIndicadores = estadoUi.errorIndicadores,
                        alRecargarIndicadores = alRecargarIndicadores,
                        alCambiarBusqueda = alCambiarBusqueda,
                        alSeleccionarCategoria = alSeleccionarCategoria,
                        alSeleccionarFiltroMovimiento = alSeleccionarFiltroMovimiento,
                        alHacerClicProducto = { sku ->
                            controladorNavegacion.navigate(PantallaRoute.DetalleProducto.crearRuta(sku))
                        },
                        alClicRegistrarMovimiento = {
                            controladorNavegacion.navigate(PantallaRoute.RegistrarMovimiento.crearRuta())
                        },
                        alAgregarProducto = alAgregarProducto
                    )
                }

                composable(
                    route = PantallaRoute.DetalleProducto.ruta,
                    arguments = listOf(navArgument("sku") { type = NavType.StringType })
                ) { entrada ->
                    val sku = entrada.arguments?.getString("sku") ?: ""
                    val producto = alObtenerProductoPorSku(sku) ?: estadoUi.productos.find { it.sku == sku }

                    PantallaDetalleProducto(
                        producto = producto,
                        categorias = estadoUi.categorias,
                        movimientos = estadoUi.movimientos,
                        usuarioActual = estadoUi.usuarioActual,
                        indicadoresClp = estadoUi.indicadoresClp,
                        alVolver = { controladorNavegacion.popBackStack() },
                        alClicAccionRapida = { skuObjetivo, tipo ->
                            controladorNavegacion.navigate(
                                PantallaRoute.RegistrarMovimiento.crearRuta(skuObjetivo, tipo.name)
                            )
                        },
                        alEditarProducto = alEditarProducto,
                        alEliminarProducto = alEliminarProducto
                    )
                }

                composable(
                    route = PantallaRoute.RegistrarMovimiento.ruta,
                    arguments = listOf(
                        navArgument("sku") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("tipo") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { entrada ->
                    val sku = entrada.arguments?.getString("sku")
                    val nombreTipo = entrada.arguments?.getString("tipo")
                    val tipoInicial = nombreTipo?.let {
                        runCatching { TipoMovimiento.valueOf(it) }.getOrDefault(TipoMovimiento.ENTRADA)
                    } ?: TipoMovimiento.ENTRADA

                    PantallaRegistrarMovimiento(
                        productos = estadoUi.productos,
                        skuInicial = sku,
                        tipoInicial = tipoInicial,
                        usuarioActual = estadoUi.usuarioActual,
                        alVolver = { controladorNavegacion.popBackStack() },
                        alGuardarMovimiento = { skuObjetivo, tipo, cantidad, nota ->
                            alRegistrarMovimiento(skuObjetivo, tipo, cantidad, nota) {
                                controladorNavegacion.popBackStack()
                            }
                        }
                    )
                }

                composable(PantallaRoute.AlertasBajoStock.ruta) {
                    PantallaAlertasBajoStock(
                        productosBajoStock = estadoUi.productosBajoStock,
                        usuarioActual = estadoUi.usuarioActual,
                        alClicProducto = { sku ->
                            controladorNavegacion.navigate(PantallaRoute.DetalleProducto.crearRuta(sku))
                        },
                        alClicReabastecer = { sku ->
                            controladorNavegacion.navigate(
                                PantallaRoute.RegistrarMovimiento.crearRuta(sku, TipoMovimiento.ENTRADA.name)
                            )
                        }
                    )
                }

                composable(PantallaRoute.HistorialMovimientos.ruta) {
                    PantallaHistorialMovimientos(
                        movimientos = estadoUi.movimientos,
                        alClicProducto = { sku ->
                            controladorNavegacion.navigate(PantallaRoute.DetalleProducto.crearRuta(sku))
                        }
                    )
                }

                composable(PantallaRoute.PanelAdmin.ruta) {
                    if (estadoUi.usuarioActual?.rol == Rol.ADMIN) {
                        PantallaPanelAdmin(
                            usuarioActual = estadoUi.usuarioActual,
                            usuarios = estadoUi.usuarios,
                            categorias = estadoUi.categorias,
                            conteoTotalProductos = estadoUi.productos.size,
                            conteoBajoStock = estadoUi.conteoBajoStock,
                            conteoTotalMovimientos = estadoUi.movimientos.size,
                            conectadoBackend = estadoUi.conectadoBackend,
                            indicadoresClp = estadoUi.indicadoresClp,
                            alClicSincronizar = alSincronizarBackend,
                            alClicCambiarUsuario = {
                                alCerrarSesion()
                                controladorNavegacion.navigate(PantallaRoute.Login.ruta) {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            alClicRestablecerDatos = alRestablecerDatos
                        )
                    } else {
                        PantallaAccesoDenegado(
                            titulo = "Acceso Restringido - Administrador",
                            mensaje = "El usuario '${estadoUi.usuarioActual?.nombre ?: "Invitado"}' no posee permisos de Administrador.",
                            alVolver = {
                                controladorNavegacion.navigate(PantallaRoute.Catalogo.ruta) {
                                    popUpTo(PantallaRoute.Catalogo.ruta) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaAccesoDenegado(
    titulo: String = "Acceso Restringido",
    mensaje: String,
    alVolver: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = alVolver, shape = RoundedCornerShape(10.dp)) {
                    Text("Volver al Catálogo")
                }
            }
        }
    }
}
