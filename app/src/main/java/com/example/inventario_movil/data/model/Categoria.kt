package com.example.inventario_movil.data.model

// Modelo de datos para las categorías de productos (Redes, Cómputo, Periféricos, etc.)
data class Categoria(
    val id: String,          // Código de categoría (ej: CAT-01)
    val nombre: String,      // Nombre de la categoría (ej: Redes & Telecom)
    val descripcion: String  // Descripción breve
)
