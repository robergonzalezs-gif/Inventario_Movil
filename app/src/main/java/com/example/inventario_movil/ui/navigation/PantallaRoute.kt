package com.example.inventario_movil.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector

// Rutas de navegación de la aplicación
sealed class PantallaRoute(val ruta: String, val titulo: String? = null, val icono: ImageVector? = null) {
    object Login : PantallaRoute("login", "Ingreso")
    object Catalogo : PantallaRoute("catalogo", "Catálogo", Icons.Default.Inventory)
    object DetalleProducto : PantallaRoute("detalle_producto/{sku}", "Detalle") {
        fun crearRuta(sku: String) = "detalle_producto/$sku"
    }
    object RegistrarMovimiento : PantallaRoute("registrar_movimiento?sku={sku}&tipo={tipo}", "Movimiento") {
        fun crearRuta(sku: String? = null, nombreTipo: String? = null): String {
            return when {
                sku != null && nombreTipo != null -> "registrar_movimiento?sku=$sku&tipo=$nombreTipo"
                sku != null -> "registrar_movimiento?sku=$sku"
                nombreTipo != null -> "registrar_movimiento?tipo=$nombreTipo"
                else -> "registrar_movimiento"
            }
        }
    }
    object AlertasBajoStock : PantallaRoute("alertas_bajo_stock", "Alertas", Icons.Default.Warning)
    object HistorialMovimientos : PantallaRoute("historial_movimientos", "Historial", Icons.Default.History)
    object PanelAdmin : PantallaRoute("panel_admin", "Admin", Icons.Default.AdminPanelSettings)
}

// Pantallas que se muestran en la barra de navegación inferior (BottomBar)
val pantallasNavegacionInferior = listOf(
    PantallaRoute.Catalogo,
    PantallaRoute.AlertasBajoStock,
    PantallaRoute.HistorialMovimientos,
    PantallaRoute.PanelAdmin
)
