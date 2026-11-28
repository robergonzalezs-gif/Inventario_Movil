package com.example.inventario_movil.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.inventario_movil.data.model.Categoria
import com.example.inventario_movil.data.model.IndicadoresEconomicosClp
import com.example.inventario_movil.data.model.Producto
import com.example.inventario_movil.data.model.Rol
import com.example.inventario_movil.data.model.Usuario
import com.example.inventario_movil.data.model.formatearClp
import com.example.inventario_movil.ui.FiltroLimiteMovimiento
import com.example.inventario_movil.ui.components.CamaraEscannerDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCatalogo(
    productos: List<Producto>,
    categorias: List<Categoria>,
    busquedaQuery: String,
    categoriaSeleccionadaId: String?,
    filtroMovimientoSeleccionado: FiltroLimiteMovimiento = FiltroLimiteMovimiento.NINGUNO,
    usuarioActual: Usuario?,
    indicadoresClp: IndicadoresEconomicosClp? = null,
    cargandoIndicadores: Boolean = false,
    errorIndicadores: String? = null,
    alRecargarIndicadores: () -> Unit = {},
    alCambiarBusqueda: (String) -> Unit,
    alSeleccionarCategoria: (String?) -> Unit,
    alSeleccionarFiltroMovimiento: (FiltroLimiteMovimiento) -> Unit = {},
    alHacerClicProducto: (String) -> Unit,
    alClicRegistrarMovimiento: () -> Unit,
    alAgregarProducto: (String, String, String, String, String, Int, Int, String, String, Long, () -> Unit) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> }
) {
    var mostrarDialogoNuevoProducto by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            // --- TARJETA API EXTERNA: INDICADORES ECONÓMICOS EN PESOS CHILENOS (CLP) ---
            TarjetaIndicadoresClp(
                indicadores = indicadoresClp,
                cargando = cargandoIndicadores,
                error = errorIndicadores,
                alRecargar = alRecargarIndicadores
            )

            // --- SECCIÓN 1: BARRA DE BÚSQUEDA ---
            OutlinedTextField(
                value = busquedaQuery,
                onValueChange = alCambiarBusqueda,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                placeholder = { Text("Buscar por SKU, producto, marca o código...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Buscar")
                },
                trailingIcon = {
                    if (busquedaQuery.isNotEmpty()) {
                        IconButton(onClick = { alCambiarBusqueda("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            // --- SECCIÓN 2: CHIPS DE FILTRO POR CATEGORÍA ---
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = categoriaSeleccionadaId == null,
                        onClick = { alSeleccionarCategoria(null) },
                        label = { Text("Todas") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }

                items(categorias, key = { it.id }) { cat ->
                    FilterChip(
                        selected = categoriaSeleccionadaId == cat.id,
                        onClick = { alSeleccionarCategoria(cat.id) },
                        label = { Text(cat.nombre) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }

            // --- SECCIÓN 3: CHIPS DE FILTRO POR LÍMITE DE MOVIMIENTOS ---
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FiltroLimiteMovimiento.entries) { filtro ->
                    FilterChip(
                        selected = filtroMovimientoSeleccionado == filtro,
                        onClick = { alSeleccionarFiltroMovimiento(filtro) },
                        label = { Text(filtro.nombreMostrar) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }

            // --- SECCIÓN 4: LISTA DE PRODUCTOS ---
            if (productos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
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
                            text = "No se encontraron productos",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(productos, key = { it.sku }) { prod ->
                        TarjetaItemProducto(
                            producto = prod,
                            alHacerClic = { alHacerClicProducto(prod.sku) }
                        )
                    }
                }
            }
        }

        // --- SECCIÓN 5: ACCIONES FLOTANTES ---
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.End
        ) {
            if (usuarioActual?.rol == Rol.ADMIN || usuarioActual?.rol == Rol.BODEGA) {
                FloatingActionButton(
                    onClick = { mostrarDialogoNuevoProducto = true },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Nuevo Producto")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Producto", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (usuarioActual?.rol != null && usuarioActual.rol != Rol.VENTAS) {
                FloatingActionButton(
                    onClick = alClicRegistrarMovimiento,
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Nuevo Movimiento")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Movimiento", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (mostrarDialogoNuevoProducto) {
            DialogoFormularioProducto(
                categorias = categorias,
                productoExistente = null,
                alCerrar = { mostrarDialogoNuevoProducto = false },
                alGuardar = { sku, nombre, desc, catId, marca, cant, min, ubicacion, barras, precioClp ->
                    alAgregarProducto(sku, nombre, desc, catId, marca, cant, min, ubicacion, barras, precioClp) {
                        mostrarDialogoNuevoProducto = false
                    }
                }
            )
        }
    }
}

/**
 * Banner compacto que muestra indicadores económicos chilenos en pesos chilenos (CLP)
 * obtenidos en tiempo real desde la API externa mindicador.cl.
 */
@Composable
fun TarjetaIndicadoresClp(
    indicadores: IndicadoresEconomicosClp?,
    cargando: Boolean,
    error: String?,
    alRecargar: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.CurrencyExchange,
                    contentDescription = "Indicadores CLP",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Indicadores Económicos Chile (CLP)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    when {
                        cargando -> Text(
                            text = "Consultando mindicador.cl...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        indicadores != null -> Text(
                            text = "UF: ${indicadores.ufFormateadaClp} • UTM: ${indicadores.utmFormateadaClp}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        else -> Text(
                            text = error ?: "Toca actualizar para cargar valores en CLP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                IconButton(onClick = alRecargar, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar indicadores CLP",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Diálogo reutilizable para Crear o Editar un producto, con selector de categoría, precio en CLP
 * y escáner de código de barras en pantalla completa.
 */
@Composable
fun DialogoFormularioProducto(
    categorias: List<Categoria>,
    productoExistente: Producto? = null,
    alCerrar: () -> Unit,
    alGuardar: (
        sku: String,
        nombre: String,
        descripcion: String,
        categoriaId: String,
        marca: String,
        cantidad: Int,
        stockMinimo: Int,
        ubicacion: String,
        codigoBarras: String,
        precioClp: Long
    ) -> Unit
) {
    val esEdicion = productoExistente != null
    var sku by remember { mutableStateOf(productoExistente?.sku ?: "SKU-NEW-") }
    var nombre by remember { mutableStateOf(productoExistente?.nombre ?: "") }
    var descripcion by remember { mutableStateOf(productoExistente?.descripcion ?: "") }
    var categoriaSeleccionadaId by remember {
        mutableStateOf(productoExistente?.categoriaId ?: categorias.firstOrNull()?.id ?: "CAT-01")
    }
    var marca by remember { mutableStateOf(productoExistente?.marca ?: "") }
    var cantidad by remember { mutableStateOf((productoExistente?.cantidadDisponible ?: 10).toString()) }
    var stockMinimo by remember { mutableStateOf((productoExistente?.stockMinimo ?: 3).toString()) }
    var precioClpTexto by remember { mutableStateOf((productoExistente?.precioClp ?: 0L).toString()) }
    var ubicacion by remember { mutableStateOf(productoExistente?.ubicacion ?: "Bodega Central") }
    var codigoBarras by remember { mutableStateOf(productoExistente?.codigoBarras ?: "") }
    var mostrarCamaraEscanner by remember { mutableStateOf(false) }

    val launcherCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) mostrarCamaraEscanner = true
    }

    val formularioValido = sku.trim().length > 4 && nombre.isNotBlank() && marca.isNotBlank()

    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text(if (esEdicion) "Editar Producto" else "Registrar Nuevo Producto") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = sku,
                    onValueChange = { if (!esEdicion) sku = it },
                    enabled = !esEdicion,
                    label = { Text("SKU Único (ej: SKU-NET-100)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del Producto *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = marca,
                    onValueChange = { marca = it },
                    label = { Text("Marca *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Selector de Categoría
                Text(
                    text = "Categoría",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categorias, key = { it.id }) { cat ->
                        FilterChip(
                            selected = categoriaSeleccionadaId == cat.id,
                            onClick = { categoriaSeleccionadaId = cat.id },
                            label = { Text(cat.nombre) }
                        )
                    }
                }

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción técnica") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = precioClpTexto,
                    onValueChange = { if (it.all { c -> c.isDigit() }) precioClpTexto = it },
                    label = { Text("Precio Unitario (CLP)") },
                    prefix = { Text("$") },
                    suffix = { Text("CLP") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { if (it.all { c -> c.isDigit() }) cantidad = it },
                        label = { Text("Stock") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stockMinimo,
                        onValueChange = { if (it.all { c -> c.isDigit() }) stockMinimo = it },
                        label = { Text("Stock Mín.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = ubicacion,
                    onValueChange = { ubicacion = it },
                    label = { Text("Ubicación en Bodega") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = codigoBarras,
                        onValueChange = { codigoBarras = it },
                        label = { Text("Código de Barras / QR") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { launcherCamara.launch(android.Manifest.permission.CAMERA) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Escanear Código",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (formularioValido) {
                        alGuardar(
                            sku,
                            nombre,
                            descripcion,
                            categoriaSeleccionadaId,
                            marca,
                            cantidad.toIntOrNull() ?: 0,
                            stockMinimo.toIntOrNull() ?: 1,
                            ubicacion,
                            codigoBarras,
                            precioClpTexto.toLongOrNull() ?: 0L
                        )
                    }
                },
                enabled = formularioValido
            ) {
                Text(if (esEdicion) "Guardar Cambios" else "Guardar Producto")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = alCerrar) {
                Text("Cancelar")
            }
        }
    )

    if (mostrarCamaraEscanner) {
        CamaraEscannerDialog(
            alEscanear = { codigo ->
                codigoBarras = codigo
                mostrarCamaraEscanner = false
            },
            alCerrar = { mostrarCamaraEscanner = false }
        )
    }
}

@Composable
fun TarjetaItemProducto(
    producto: Producto,
    alHacerClic: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { alHacerClic() },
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
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "${producto.sku} • ${producto.nombreCategoria}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                InsigniaStock(producto = producto)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Marca: ${producto.marca}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (producto.precioClp > 0L) {
                    Text(
                        text = formatearClp(producto.precioClp),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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
                        text = "${producto.cantidadDisponible} unidades",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = if (producto.esBajoStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Mínimo Requerido",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "${producto.stockMinimo} u.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun InsigniaStock(producto: Producto) {
    if (producto.esBajoStock) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Bajo Stock",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Stock Bajo",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        ) {
            Text(
                text = "Disponible",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
