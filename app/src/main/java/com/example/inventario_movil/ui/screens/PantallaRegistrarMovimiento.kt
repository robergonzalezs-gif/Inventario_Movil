package com.example.inventario_movil.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventario_movil.data.model.Producto
import com.example.inventario_movil.data.model.Rol
import com.example.inventario_movil.data.model.TipoMovimiento
import com.example.inventario_movil.data.model.Usuario
import com.example.inventario_movil.data.repository.RepositorioInventario
import com.example.inventario_movil.ui.components.CamaraEscannerDialog

// Pantalla para registrar movimientos de entrada, salida o ajuste en el inventario con buscador dinámico por semejanza
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistrarMovimiento(
    productos: List<Producto>,
    skuInicial: String? = null,
    tipoInicial: TipoMovimiento = TipoMovimiento.ENTRADA,
    usuarioActual: Usuario?,
    alVolver: () -> Unit,
    alGuardarMovimiento: (sku: String, tipo: TipoMovimiento, cantidad: Int, nota: String) -> Unit
) {
    var productoSeleccionado by remember(productos, skuInicial) {
        mutableStateOf(
            productos.find { it.sku.equals(skuInicial, ignoreCase = true) }
        )
    }

    var busquedaProductoQuery by remember { mutableStateOf("") }
    var tipoSeleccionado by remember(tipoInicial) { mutableStateOf(tipoInicial) }
    var entradaCantidad by remember { mutableStateOf("1") }
    var notaReferencia by remember { mutableStateOf("") }

    val cantidad = entradaCantidad.toIntOrNull() ?: 0

    // Definición de tipos de movimiento según los permisos del rol activo
    val tiposMovimientoPermitidos = remember(usuarioActual?.rol) {
        when (usuarioActual?.rol) {
            Rol.BODEGA -> listOf(TipoMovimiento.ENTRADA, TipoMovimiento.SALIDA)
            else -> TipoMovimiento.entries // SUPERVISOR y ADMIN tienen habilitados ENTRADA, SALIDA y AJUSTE
        }
    }

    // Filtro por semejanza de nombre, SKU o marca en tiempo real
    val productosSemejantesFiltrados = remember(busquedaProductoQuery, productos) {
        if (busquedaProductoQuery.isBlank()) {
            productos.take(10) // Muestra los primeros 10 si la búsqueda está vacía
        } else {
            productos.filter { prod ->
                prod.nombre.contains(busquedaProductoQuery, ignoreCase = true) ||
                        prod.sku.contains(busquedaProductoQuery, ignoreCase = true) ||
                        prod.marca.contains(busquedaProductoQuery, ignoreCase = true)
            }
        }
    }

    // Validación de stock para salidas e insumos
    val mensajeErrorValidacionStock: String? = when {
        productoSeleccionado == null -> "Seleccione un producto del buscador"
        cantidad <= 0 -> "Ingrese una cantidad mayor a 0"
        tipoSeleccionado == TipoMovimiento.SALIDA && (productoSeleccionado?.cantidadDisponible ?: 0) < cantidad ->
            "Stock insuficiente. Disponible: ${productoSeleccionado?.cantidadDisponible ?: 0} u., Solicitado: $cantidad u."
        else -> null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Movimiento") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        // Control de permisos para el rol VENTAS (Solo consulta)
        if (usuarioActual?.rol == Rol.VENTAS) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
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
                            text = "Acceso Restringido - Rol Ventas",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "El rol Ventas solo tiene permisos de consulta de stock y catálogo. No está autorizado para registrar entradas, salidas o ajustes de inventario.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = alVolver,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Volver")
                        }
                    }
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // --- BLOQUE 1: USUARIO RESPONSABLE ACTIVO ---
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Usuario Responsable:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "${usuarioActual?.nombre ?: "Sin Usuario"} (${usuarioActual?.rol?.nombreMostrar ?: ""})",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // --- COMPONENTE 3: ESCÁNER DE CÓDIGOS DE BARRAS CON CÁMARA (CameraX + ML Kit) ---
            var mostrarCamaraReal by remember { mutableStateOf(false) }
            var mensajeEscaneo by remember { mutableStateOf<String?>(null) }
            val launcherPermisoCamara = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { concedido ->
                if (concedido) {
                    mostrarCamaraReal = true
                } else {
                    mensajeEscaneo = "Permiso de cámara denegado. Puede buscar el producto manualmente abajo."
                }
            }

            OutlinedButton(
                onClick = {
                    mensajeEscaneo = null
                    launcherPermisoCamara.launch(android.Manifest.permission.CAMERA)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Escanear Código de Barras con Cámara", fontWeight = FontWeight.Bold)
            }

            mensajeEscaneo?.let { info ->
                Text(
                    text = info,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (mostrarCamaraReal) {
                CamaraEscannerDialog(
                    alEscanear = { codigo ->
                        mostrarCamaraReal = false
                        val encontrado = productos.find {
                            it.codigoBarras.equals(codigo, ignoreCase = true) ||
                                it.sku.equals(codigo, ignoreCase = true)
                        }
                        if (encontrado != null) {
                            productoSeleccionado = encontrado
                            busquedaProductoQuery = ""
                            mensajeEscaneo = null
                        } else {
                            busquedaProductoQuery = codigo
                            mensajeEscaneo = "Código '$codigo' no coincide exactamente. Se aplicó en el buscador."
                        }
                    },
                    alCerrar = { mostrarCamaraReal = false }
                )
            }

            // --- BLOQUE 2: BUSCADOR INTERACTIVO POR NOMBRE / SEMEJANZA ---
            Text(
                text = "1. Seleccione Producto",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            if (productoSeleccionado != null) {
                // Producto ya seleccionado -> Muestra tarjeta de confirmación y opción para cambiar
                val prod = productoSeleccionado!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "SKU: ${prod.sku}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            OutlinedButton(
                                onClick = { productoSeleccionado = null },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Cambiar", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = prod.nombre,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        Text(
                            text = "Marca: ${prod.marca} | Categoría: ${prod.nombreCategoria}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Stock Actual Disponible: ${prod.cantidadDisponible} unidades",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (prod.esBajoStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            } else {
                // Sin producto seleccionado -> Buscador dinámico por coincidencia/semejanza
                OutlinedTextField(
                    value = busquedaProductoQuery,
                    onValueChange = { busquedaProductoQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Escriba nombre, SKU o marca...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    },
                    trailingIcon = {
                        if (busquedaProductoQuery.isNotEmpty()) {
                            IconButton(onClick = { busquedaProductoQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Text(
                    text = if (busquedaProductoQuery.isBlank())
                        "Sugerencias de productos (${productosSemejantesFiltrados.size}):"
                    else
                        "Resultados semejantes encontrados (${productosSemejantesFiltrados.size}):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )

                if (productosSemejantesFiltrados.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No hay productos que coincidan con '$busquedaProductoQuery'",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        productosSemejantesFiltrados.forEach { prod ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        productoSeleccionado = prod
                                        busquedaProductoQuery = ""
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = prod.nombre,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "SKU: ${prod.sku} • Marca: ${prod.marca}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (prod.esBajoStock) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "${prod.cantidadDisponible} u.",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- BLOQUE 3: TIPO DE MOVIMIENTO (Entrada, Salida, Ajuste) ---
            Text(
                text = "2. Tipo de Movimiento",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tiposMovimientoPermitidos.forEachIndexed { index, tipo ->
                    SegmentedButton(
                        selected = tipoSeleccionado == tipo,
                        onClick = { tipoSeleccionado = tipo },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tiposMovimientoPermitidos.size)
                    ) {
                        Text(text = tipo.nombreMostrar, fontSize = 12.sp)
                    }
                }
            }

            // --- BLOQUE 4: CONTROLES DE CANTIDAD (+ / -) ---
            Text(
                text = "3. Cantidad",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = {
                        if (cantidad > 1) entradaCantidad = (cantidad - 1).toString()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Restar", modifier = Modifier.size(32.dp))
                }

                OutlinedTextField(
                    value = entradaCantidad,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) entradaCantidad = input
                    },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                IconButton(
                    onClick = { entradaCantidad = (cantidad + 1).toString() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Sumar", modifier = Modifier.size(32.dp))
                }
            }

            // --- BLOQUE 5: OBSERVACIÓN / REFERENCIA ---
            Text(
                text = "4. Observación / Documento de Referencia",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            OutlinedTextField(
                value = notaReferencia,
                onValueChange = { notaReferencia = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ej: Guía de despacho #402, Reabastecimiento de bodega...") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp)
            )

            // --- BLOQUE 6: VISTA PREVIA DE IMPACTO EN STOCK ---
            productoSeleccionado?.let { prod ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Vista Previa de Impacto en Stock",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.outline
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val stockProyectado = when (tipoSeleccionado) {
                            TipoMovimiento.ENTRADA -> prod.cantidadDisponible + cantidad
                            TipoMovimiento.SALIDA -> prod.cantidadDisponible - cantidad
                            TipoMovimiento.AJUSTE -> cantidad
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Stock Actual:")
                            Text("${prod.cantidadDisponible} unidades", fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Operación (${tipoSeleccionado.nombreMostrar}):")
                            Text(
                                text = when (tipoSeleccionado) {
                                    TipoMovimiento.ENTRADA -> "+$cantidad u."
                                    TipoMovimiento.SALIDA -> "-$cantidad u."
                                    TipoMovimiento.AJUSTE -> "=$cantidad u."
                                },
                                fontWeight = FontWeight.Bold,
                                color = when (tipoSeleccionado) {
                                    TipoMovimiento.ENTRADA -> MaterialTheme.colorScheme.primary
                                    TipoMovimiento.SALIDA -> MaterialTheme.colorScheme.error
                                    TipoMovimiento.AJUSTE -> MaterialTheme.colorScheme.tertiary
                                }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Stock Proyectado:")
                            Text(
                                text = "$stockProyectado unidades",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = if (stockProyectado <= prod.stockMinimo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // --- BLOQUE 7: MENSAJE DE ADVERTENCIA DE VALIDACIÓN ---
            mensajeErrorValidacionStock?.let { error ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- COMPONENTE 2: MOTOR DE VIBRACIÓN (Haptic Feedback) ---
            val haptic = LocalHapticFeedback.current

            // --- BLOQUE 8: BOTÓN CONFIRMAR Y GUARDAR ---
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    productoSeleccionado?.let { prod ->
                        alGuardarMovimiento(prod.sku, tipoSeleccionado, cantidad, notaReferencia)
                    }
                },
                enabled = mensajeErrorValidacionStock == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirmar y Guardar Movimiento", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun PantallaRegistrarMovimientoPreview() {
    val muestra = Producto(
        "SKU-TEL-102", "Switch Gestionable 24p PoE+", "Switch TP-Link L2+",
        "CAT-01", "Redes & Telecom", "TP-Link", 3, 5
    )
    com.example.inventario_movil.ui.theme.Inventario_MovilTheme {
        PantallaRegistrarMovimiento(
            productos = listOf(muestra),
            skuInicial = "SKU-TEL-102",
            tipoInicial = TipoMovimiento.ENTRADA,
            usuarioActual = RepositorioInventario().usuariosPredeterminados.first(),
            alVolver = {},
            alGuardarMovimiento = { _, _, _, _ -> }
        )
    }
}
