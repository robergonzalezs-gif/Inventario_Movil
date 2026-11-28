package com.example.inventario_movil.data.model

// Roles de usuario disponibles en el sistema con su nombre visible y permisos
enum class Rol(
    val nombreMostrar: String,
    val descripcion: String
) {
    BODEGA("Bodega / Inventario", "Consulta catálogo, existencias y registra entradas/salidas"),
    VENTAS("Ventas", "Consulta disponibilidad de stock de productos"),
    SUPERVISOR("Supervisor / Admin", "Revisa existencias, límites de stock bajo y trazabilidad"),
    ADMIN("Administrador MVP", "Gestiona usuarios, categorías y parámetros del sistema")
}

// Modelo de datos para representar a cada usuario con sus credenciales de acceso
data class Usuario(
    val id: String,          // Identificador único (ej: USR-001)
    val usuario: String,     // Nombre de usuario para iniciar sesión (ej: cbodega)
    val nombre: String,      // Nombre completo (ej: Carlos Bodega)
    val correo: String,      // Correo electrónico
    val clave: String,       // Contraseña personal de acceso
    val rol: Rol             // Rol asignado (BODEGA, VENTAS, SUPERVISOR, ADMIN)
)
