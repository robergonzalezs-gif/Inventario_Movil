package com.example.inventario_movil.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.inventario_movil.data.model.Producto
import com.example.inventario_movil.data.model.Rol
import com.example.inventario_movil.data.model.Usuario
import com.example.inventario_movil.data.repository.RepositorioInventario
import com.example.inventario_movil.ui.theme.Inventario_MovilTheme

// =========================================================================================
// PANTALLA PRINCIPAL DE ALERTAS DE BAJO STOCK
// =========================================================================================

/**
 * Pantalla que lista automáticamente los productos e insumos que se encuentran en nivel crítico o bajo stock.
 *
 * Muestra una cabecera informativa de advertencia, una lista de tarjetas de alerta con detalles de faltantes,
 * y permite navegar al detalle del producto o iniciar una acción directa de reabastecimiento si el usuario
 * posee los permisos adecuados (Bodega o Admin).
 *
 * @param productosBajoStock Lista de productos cuya cantidad disponible es menor o igual a su stock mínimo.
 * @param usuarioActual Usuario autenticado activo para verificar roles y permisos de reabastecimiento.
 * @param alClicProducto Callback al hacer clic en un producto para consultar su ficha detallada por SKU.
 * @param alClicReabastecer Callback al presionar el botón de reabastecer para registrar una entrada de stock.
 */
@Composable
fun PantallaAlertasBajoStock(
    productosBajoStock: List<Producto>,
    usuarioActual: Usuario?,
    alClicProducto: (String) -> Unit,
    alClicReabastecer: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {

        // --- SECCIÓN 1: BANNER DE ENCABEZADO / ALERTA CRÍTICA ---
        // Destaca en color rojo/error el estado de alerta del inventario
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ícono de advertencia
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Alertas de Stock Bajo / Crítico",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "${productosBajoStock.size} productos requieren atención o reabastecimiento",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        // --- SECCIÓN 2: CONTROL DE ESTADO VACÍO VS LISTA DE ALERTAS ---
        if (productosBajoStock.isEmpty()) {
            // Pantalla de estado saludable cuando ningún producto requiere reabastecimiento
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "¡Niveles de Stock Saludables!",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ningún producto se encuentra por debajo del stock mínimo configurado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            // --- SECCIÓN 3: LISTA RECICLABLE DE TARJETAS DE ALERTA ---
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(productosBajoStock, key = { it.sku }) { prod ->
                    TarjetaAlertaBajoStock(
                        producto = prod,
                        usuarioActual = usuarioActual,
                        alClicProducto = { alClicProducto(prod.sku) },
                        alClicReabastecer = { alClicReabastecer(prod.sku) }
                    )
                }
            }
        }
    }
}

// =========================================================================================
// COMPONENTE TARJETA DE ALERTA DE PRODUCTO
// =========================================================================================

/**
 * Tarjeta individual que muestra los detalles del producto en estado de bajo stock.
 * Muestra el cálculo de unidades faltantes, stock disponible vs mínimo, y botones de acción según el rol del usuario.
 *
 * @param producto Información del producto crítico a renderizar.
 * @param usuarioActual Usuario autenticado para determinar permisos de la acción de reabastecer.
 * @param alClicProducto Callback para navegar al detalle de este producto.
 * @param alClicReabastecer Callback para ir al formulario de registro de movimiento de entrada.
 */
@Composable
fun TarjetaAlertaBajoStock(
    producto: Producto,
    usuarioActual: Usuario?,
    alClicProducto: () -> Unit,
    alClicReabastecer: () -> Unit
) {
    // Cálculo de las unidades faltantes para alcanzar el stock mínimo requerido
    val faltante = producto.stockMinimo - producto.cantidadDisponible

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // --- CABECERA DE TARJETA: SKU Y UNIDADES FALTANTES ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = "SKU: ${producto.sku}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Faltante mín: +$faltante u.",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- DATOS DEL PRODUCTO: NOMBRE, CATEGORÍA Y MARCA ---
            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Text(
                text = "Categoría: ${producto.nombreCategoria} | Marca: ${producto.marca}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // --- COMPARATIVA DE STOCK: DISPONIBLE VS MÍNIMO EXIGIDO ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Stock Disponible",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "${producto.cantidadDisponible} u.",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Stock Mínimo Exigido",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "${producto.stockMinimo} u.",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- ACCIONES DE LA TARJETA: NAVEGACIÓN Y REABASTECIMIENTO ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Botón para ver la ficha completa del producto
                Button(
                    onClick = alClicProducto,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Ver Detalle")
                }

                // Botón de reabastecimiento directo (habilitado para Bodega, Supervisor y Admin)
                if (usuarioActual?.rol != null && usuarioActual.rol != Rol.VENTAS) {
                    Button(
                        onClick = alClicReabastecer,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reabastecer")
                    }
                }
            }
        }
    }
}

// =========================================================================================
// VISTAS PREVIAS (COMPOSE PREVIEWS)
// =========================================================================================

/**
 * Vista previa de la pantalla [PantallaAlertasBajoStock] con lista de productos en estado crítico.
 */
@Preview(showBackground = true)
@Composable
fun PantallaAlertasBajoStockPreview() {
    val repositorioMuestra = RepositorioInventario()
    val usuarioMuestra = repositorioMuestra.usuariosPredeterminados.first()
    val productosBajoStockMuestra = remember {
        repositorioMuestra.productos.value.filter { it.esBajoStock }
    }

    Inventario_MovilTheme {
        PantallaAlertasBajoStock(
            productosBajoStock = productosBajoStockMuestra,
            usuarioActual = usuarioMuestra,
            alClicProducto = {},
            alClicReabastecer = {}
        )
    }
}

/**
 * Vista previa de la pantalla [PantallaAlertasBajoStock] en estado saludable (sin productos con bajo stock).
 */
@Preview(showBackground = true)
@Composable
fun PantallaAlertasBajoStockVaciaPreview() {
    val repositorioMuestra = RepositorioInventario()
    val usuarioMuestra = repositorioMuestra.usuariosPredeterminados.first()

    Inventario_MovilTheme {
        PantallaAlertasBajoStock(
            productosBajoStock = emptyList(),
            usuarioActual = usuarioMuestra,
            alClicProducto = {},
            alClicReabastecer = {}
        )
    }
}
