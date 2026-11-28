package com.example.inventario_movil.data.model

import java.text.NumberFormat
import java.util.Locale

// Modelo de datos que representa cada producto tecnológico en bodega
data class Producto(
    val sku: String,               // Código único del producto (ej: SKU-TEL-101)
    val nombre: String,            // Nombre del producto
    val descripcion: String,       // Descripción detallada
    val categoriaId: String,       // ID de la categoría vinculada
    val nombreCategoria: String,   // Nombre legible de la categoría
    val marca: String,             // Marca del producto (ej: Cisco, Lenovo)
    val cantidadDisponible: Int,   // Cantidad actual disponible en stock
    val stockMinimo: Int,          // Límite de stock mínimo antes de alerta
    val ubicacion: String = "Bodega Principal - Estante A1", // Ubicación física
    val codigoBarras: String = "", // Código de barras / QR
    val precioClp: Long = 0L       // Precio unitario en pesos chilenos (CLP)
) {
    // Retorna true si el stock actual es menor o igual al mínimo exigido
    val esBajoStock: Boolean
        get() = cantidadDisponible <= stockMinimo

    // Retorna el texto del estado de stock
    val textoEstadoStock: String
        get() = if (esBajoStock) "Stock Crítico / Bajo" else "Disponible"

    // Valor total del inventario disponible para este producto en CLP
    val valorTotalStockClp: Long
        get() = precioClp * cantidadDisponible
}

fun formatearClp(monto: Long): String {
    val formato = NumberFormat.getIntegerInstance(Locale("es", "CL"))
    return "$${formato.format(monto)} CLP"
}
