package com.example.inventario_movil.data.model

// Tipos de operaciones registrables en el inventario
enum class TipoMovimiento(val nombreMostrar: String) {
    ENTRADA("Entrada de Stock"),   // Aumenta existencias (+)
    SALIDA("Salida de Stock"),     // Disminuye existencias (-)
    AJUSTE("Ajuste de Inventario") // Fija existencias (=)
}

// Registro histórico de trazabilidad para cada transacción realizada
data class MovimientoInventario(
    val id: String,                  // ID único del movimiento (ej: MOV-001)
    val sku: String,                 // SKU del producto afectado
    val nombreProducto: String,      // Nombre del producto
    val tipo: TipoMovimiento,        // Tipo (ENTRADA, SALIDA, AJUSTE)
    val cantidad: Int,               // Cantidad involucrada
    val usuarioId: String,          // ID del usuario responsable
    val nombreUsuario: String,       // Nombre del usuario responsable
    val rolUsuario: Rol,             // Rol del usuario al momento de operar
    val fechaHoraFormateada: String, // Fecha y hora formateada (DD-MM-YYYY HH:mm)
    val notaReferencia: String       // Observación o número de documento
)
