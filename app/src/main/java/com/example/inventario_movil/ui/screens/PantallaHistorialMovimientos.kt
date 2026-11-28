package com.example.inventario_movil.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.inventario_movil.data.model.MovimientoInventario
import com.example.inventario_movil.data.model.TipoMovimiento

// Pantalla de historial y trazabilidad de movimientos de inventario
@Composable
fun PantallaHistorialMovimientos(
    movimientos: List<MovimientoInventario>,
    alClicProducto: (String) -> Unit
) {
    var filtroTipoSeleccionado by remember { mutableStateOf<TipoMovimiento?>(null) }

    val movimientosFiltrados = if (filtroTipoSeleccionado == null) {
        movimientos
    } else {
        movimientos.filter { it.tipo == filtroTipoSeleccionado }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Barra de chips de filtro por tipo de movimiento
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filtroTipoSeleccionado == null,
                    onClick = { filtroTipoSeleccionado = null },
                    label = { Text("Todos (${movimientos.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }

            items(TipoMovimiento.entries) { tipo ->
                val conteo = movimientos.count { it.tipo == tipo }
                FilterChip(
                    selected = filtroTipoSeleccionado == tipo,
                    onClick = {
                        filtroTipoSeleccionado = if (filtroTipoSeleccionado == tipo) null else tipo
                    },
                    label = { Text("${tipo.nombreMostrar} ($conteo)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }

        if (movimientosFiltrados.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No hay registros para este filtro",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(movimientosFiltrados, key = { it.id }) { mov ->
                    TarjetaItemHistorial(
                        movimiento = mov,
                        alClicProducto = { alClicProducto(mov.sku) }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaItemHistorial(
    movimiento: MovimientoInventario,
    alClicProducto: () -> Unit
) {
    val colorBadge = when (movimiento.tipo) {
        TipoMovimiento.ENTRADA -> MaterialTheme.colorScheme.primary
        TipoMovimiento.SALIDA -> MaterialTheme.colorScheme.error
        TipoMovimiento.AJUSTE -> MaterialTheme.colorScheme.tertiary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { alClicProducto() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorBadge.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = movimiento.tipo.nombreMostrar,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colorBadge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = movimiento.id,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                Text(
                    text = movimiento.fechaHoraFormateada,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = movimiento.nombreProducto,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "SKU: ${movimiento.sku}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = when (movimiento.tipo) {
                        TipoMovimiento.ENTRADA -> "+${movimiento.cantidad}"
                        TipoMovimiento.SALIDA -> "-${movimiento.cantidad}"
                        TipoMovimiento.AJUSTE -> "=${movimiento.cantidad}"
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = colorBadge
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "Responsable: ${movimiento.nombreUsuario} (${movimiento.rolUsuario.nombreMostrar})",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    if (movimiento.notaReferencia.isNotBlank()) {
                        Text(
                            text = "Nota: ${movimiento.notaReferencia}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
