# Inventario Móvil TI

Aplicación móvil Android (**Jetpack Compose + MVVM + Retrofit**) lista para instalar mediante **APK firmado (`app-release.apk`)**, conectada directamente a **microservicios propios en Spring Boot + MySQL desplegados en la nube (Railway Cloud)** y a una **API externa de indicadores económicos en pesos chilenos (CLP)**.

> **Instalación directa (sin configuración local):** No se requiere instalar Docker ni MySQL para usar o evaluar la aplicación. Basta con instalar el APK firmado en cualquier dispositivo Android (Android 8.0+) o emulador con acceso a internet; todos los ingresos, ediciones y movimientos persisten en la base de datos MySQL en la nube incluso si se desinstala la app o se cambia de equipo.

---

## Arquitectura del Proyecto

1. **App Móvil Android (`app/`)**:
   - **UI**: Jetpack Compose Material 3 con 7 pantallas (Login + Biometría, Catálogo, Detalle de Producto, Registrar Movimiento + Escáner CameraX/ML Kit, Alertas de Bajo Stock, Historial de Movimientos y Panel Admin).
   - **Arquitectura**: MVVM con `StateFlow`, `RepositorioInventario` y clientes Retrofit desacoplados.
   - **API Externa en CLP**: Consume `https://mindicador.cl/api` de forma aislada para mostrar **UF** y **UTM** en **pesos chilenos (CLP)** y valorización del stock sin interferir con los microservicios propios.

2. **Microservicios Spring Boot + MySQL en la Nube (`backend/`)**:
   - **`ms-inventario`** (Spring Boot 3.4 + JPA + MySQL): CRUD completo de Productos (`GET/POST/PUT/DELETE /api/v1/productos`), Categorías (`/api/v1/categorias`) y Movimientos (`/api/v1/movimientos` con actualización transaccional de stock).
     - **Endpoint en producción (HTTPS)**: `https://inventariomovil-production.up.railway.app/api/v1/`
     - **Health check**: `https://inventariomovil-production.up.railway.app/api/v1/health`
   - **`ms-usuarios`** (Spring Boot 3.4 + JPA + MySQL): Autenticación (`POST /api/v1/auth/login`) y gestión de usuarios (`/api/v1/usuarios`).
     - **Endpoint en producción (HTTPS)**: `https://ms-usuarios-production-0397ba84.up.railway.app/api/v1/`
     - **Health check**: `https://ms-usuarios-production-0397ba84.up.railway.app/api/v1/health`

---

## Credenciales de Prueba

| Usuario | Correo | Contraseña | Rol |
| :--- | :--- | :--- | :--- |
| `cbodega` | `carlos.bodega@digitaltotal.cl` | `bodega123` | Bodega (Catálogo, Productos, Entradas/Salidas) |
| `aventas` | `ana.ventas@digitaltotal.cl` | `ventas123` | Ventas (Solo consulta de stock) |
| `msupervisor` | `mariano.sup@digitaltotal.cl` | `super123` | Supervisor (Consultas, Alertas y Ajustes) |
| `eadmin` | `elena.admin@digitaltotal.cl` | `admin123` | Administrador (Acceso total + Panel Admin) |

---

## Pruebas Unitarias y Cobertura (JaCoCo)

- **App Android (Kotest + MockK + Coroutines Test + JaCoCo ≥ 80%)**:
  ```bash
  ./gradlew testDebugUnitTest jacocoTestReport
  ```
  Cobertura verificada en la capa lógica: **87.08% instrucciones / 95.29% líneas**.
  Reporte HTML generado en `app/build/reports/jacoco/jacocoTestReport/html/index.html`.
- **Microservicios Backend (Spring Boot Test + H2)**:
  ```bash
  cd backend
  ./gradlew test
  ```

---

## Firma Digital y APK Release

- La configuración de firma (`signingConfigs`) se encuentra en `app/build.gradle.kts` y utiliza `keystore.properties` (ver plantilla `keystore.properties.example`) apuntando a `app/inventario-release.jks`.
- El APK firmado (`app-release.apk`) está verificado mediante `apksigner verify` (APK Signature Scheme v2, RSA 2048 bits).

---

## (Opcional) Ejecución Local del Backend para Desarrollo

Los microservicios ya operan en la nube de Railway, pero si se desea levantar una instancia local para desarrollo:
```bash
cd backend
docker compose up -d --build
```
- **MySQL 8**: `localhost:3307` (`root` / `root`, script de esquema en `backend/sql/init_mysql.sql`)
- **`ms-inventario`**: `http://localhost:8080/api/v1/productos`
- **`ms-usuarios`**: `http://localhost:8081/api/v1/usuarios`
