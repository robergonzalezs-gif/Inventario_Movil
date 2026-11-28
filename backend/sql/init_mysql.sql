-- ============================================================================
-- Script de Inicialización MySQL para Microservicios de Inventario Móvil TI
-- Bases de datos: inventario_db (ms-inventario:8080) y usuarios_db (ms-usuarios:8081)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS inventario_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS usuarios_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Esquema: inventario_db
-- ----------------------------------------------------------------------------
USE inventario_db;

CREATE TABLE IF NOT EXISTS categorias (
    id VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS productos (
    sku VARCHAR(40) PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    categoria_id VARCHAR(20) NOT NULL,
    nombre_categoria VARCHAR(100) NOT NULL,
    marca VARCHAR(80) NOT NULL,
    cantidad_disponible INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 1,
    ubicacion VARCHAR(150) NOT NULL,
    codigo_barras VARCHAR(80) NOT NULL DEFAULT '',
    precio_clp BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS movimientos (
    id VARCHAR(40) PRIMARY KEY,
    sku VARCHAR(40) NOT NULL,
    nombre_producto VARCHAR(150) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    usuario_id VARCHAR(30) NOT NULL,
    nombre_usuario VARCHAR(120) NOT NULL,
    rol_usuario VARCHAR(30) NOT NULL,
    fecha_hora_formateada VARCHAR(30) NOT NULL,
    nota_referencia VARCHAR(255) NOT NULL,
    creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- Esquema: usuarios_db
-- ----------------------------------------------------------------------------
USE usuarios_db;

CREATE TABLE IF NOT EXISTS usuarios (
    id VARCHAR(30) PRIMARY KEY,
    usuario VARCHAR(60) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE,
    clave VARCHAR(120) NOT NULL,
    rol VARCHAR(30) NOT NULL
);
