package com.example.inventario_movil.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.inventario_movil.data.model.Categoria
import com.example.inventario_movil.data.model.IndicadoresEconomicosClp
import com.example.inventario_movil.data.model.MovimientoInventario
import com.example.inventario_movil.data.model.Producto
import com.example.inventario_movil.data.model.Rol
import com.example.inventario_movil.data.model.TipoMovimiento
import com.example.inventario_movil.data.model.Usuario
import com.example.inventario_movil.data.model.formatearClp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleProducto(
    producto: Producto?,
    categorias: List<Categoria> = emptyList(),
    movimientos: List<MovimientoInventario>,
    usuarioActual: Usuario?,
    indicadoresClp: IndicadoresEconomicosClp? = null,
    alVolver: () -> Unit,
    alClicAccionRapida: (String, TipoMovimiento) -> Unit,
    alEditarProducto: (String, String, String, String, String, Int, Int, String, String, Long, () -> Unit) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    alEliminarProducto: (String, () -> Unit) -> Unit = { _, _ -> }
) {
    if (producto == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detalle de Producto") },
                    navigationIcon = {
                        IconButton(onClick = alVolver) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Producto no encontrado o SKU inválido", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = alVolver) { Text("Volver al Catálogo") }
            }
        }
        return
    }

    val movimientosProducto = movimientos.filter { it.sku.equals(producto.sku, ignoreCase = true) }
    var mostrarDialogoEditar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle: ${producto.sku}") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- SECCIÓN 1: INFORMACIÓN PRINCIPAL ---
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = producto.nombreCategoria,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            InsigniaStock(producto = producto)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = producto.nombre,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Marca: ${producto.marca} | SKU: ${producto.sku}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = producto.descripcion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = producto.ubicacion,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.QrCode,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Código QR/Barras: ${producto.codigoBarras.ifEmpty { producto.sku }}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // --- VALORIZACIÓN EN PESOS CHILENOS (CLP) + EQUIVALENCIA UF (API EXTERNA) ---
            if (producto.precioClp > 0L) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Valorización en Pesos Chilenos (CLP)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Precio Unitario:", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = formatearClp(producto.precioClp),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Valor Total en Bodega:", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = formatearClp(producto.valorTotalStockClp),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            indicadoresClp?.let { ind ->
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Ref. UF hoy (${ind.ufFormateadaClp}):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = ind.calcularEquivalenteUf(producto.valorTotalStockClp),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- SECCIÓN 2: ALERTA BAJO STOCK ---
            if (producto.esBajoStock) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "¡Alerta de Stock Mínimo Alcanzado!",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "El stock actual (${producto.cantidadDisponible} u.) es menor o igual al mínimo (${producto.stockMinimo} u.).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // --- SECCIÓN 3: RESUMEN INVENTARIO ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Estado del Inventario",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Stock Actual", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                                Text(
                                    text = "${producto.cantidadDisponible}",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (producto.esBajoStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                )
                                Text("unidades", style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Stock Mínimo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                                Text(
                                    text = "${producto.stockMinimo}",
                                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text("unidades", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // --- SECCIÓN 4: ACCIONES RÁPIDAS ---
            if (usuarioActual?.rol != null && usuarioActual.rol != Rol.VENTAS) {
                item {
                    Text(
                        text = "Acciones Rápidas de Movimiento",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { alClicAccionRapida(producto.sku, TipoMovimiento.ENTRADA) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AddCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Entrada", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { alClicAccionRapida(producto.sku, TipoMovimiento.SALIDA) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.RemoveCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salida", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // --- SECCIÓN 5: EDITAR Y ELIMINAR PRODUCTO (CRUD COMPLETO) ---
            if (usuarioActual?.rol == Rol.ADMIN || usuarioActual?.rol == Rol.BODEGA) {
                item {
                    var mostrarDialogoEliminar by remember { mutableStateOf(false) }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { mostrarDialogoEditar = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Editar Datos del Producto", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { mostrarDialogoEliminar = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Eliminar Producto del Inventario", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (mostrarDialogoEliminar) {
                        AlertDialog(
                            onDismissRequest = { mostrarDialogoEliminar = false },
                            title = { Text("¿Eliminar producto?") },
                            text = { Text("¿Está seguro que desea eliminar permanentemente '${producto.nombre}' (SKU: ${producto.sku})?") },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        mostrarDialogoEliminar = false
                                        alEliminarProducto(producto.sku) { alVolver() }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) { Text("Eliminar") }
                            },
                            dismissButton = {
                                OutlinedButton(onClick = { mostrarDialogoEliminar = false }) { Text("Cancelar") }
                            }
                        )
                    }
                }
            }

            // --- SECCIÓN 6: HISTORIAL DEL PRODUCTO ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Trazabilidad / Historial (${movimientosProducto.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            if (movimientosProducto.isEmpty()) {
                item {
                    Text(
                        text = "No se registran movimientos para este producto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(movimientosProducto, key = { it.id }) { mov ->
                    TarjetaItemMovimiento(movimiento = mov)
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (mostrarDialogoEditar) {
        DialogoFormularioProducto(
            categorias = categorias,
            productoExistente = producto,
            alCerrar = { mostrarDialogoEditar = false },
            alGuardar = { sku, nombre, desc, catId, marca, cant, min, ubicacion, barras, precioClp ->
                alEditarProducto(sku, nombre, desc, catId, marca, cant, min, ubicacion, barras, precioClp) {
                    mostrarDialogoEditar = false
                }
            }
        )
    }
}

@Composable
fun TarjetaItemMovimiento(movimiento: MovimientoInventario) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val colorBadge = when (movimiento.tipo) {
                        TipoMovimiento.ENTRADA -> MaterialTheme.colorScheme.primary
                        TipoMovimiento.SALIDA -> MaterialTheme.colorScheme.error
                        TipoMovimiento.AJUSTE -> MaterialTheme.colorScheme.tertiary
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colorBadge.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = movimiento.tipo.nombreMostrar,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colorBadge,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = movimiento.fechaHoraFormateada,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Usuario: ${movimiento.nombreUsuario} (${movimiento.rolUsuario.nombreMostrar})",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                )
                if (movimiento.notaReferencia.isNotBlank()) {
                    Text(
                        text = "Obs: ${movimiento.notaReferencia}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = when (movimiento.tipo) {
                    TipoMovimiento.ENTRADA -> "+${movimiento.cantidad}"
                    TipoMovimiento.SALIDA -> "-${movimiento.cantidad}"
                    TipoMovimiento.AJUSTE -> "=${movimiento.cantidad}"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = when (movimiento.tipo) {
                        TipoMovimiento.ENTRADA -> MaterialTheme.colorScheme.primary
                        TipoMovimiento.SALIDA -> MaterialTheme.colorScheme.error
                        TipoMovimiento.AJUSTE -> MaterialTheme.colorScheme.tertiary
                    }
                )
            )
        }
    }
}
