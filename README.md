# Inventario Móvil TI

Aplicación móvil Android (Jetpack Compose + MVVM + Retrofit) integrada con **microservicios reales en Spring Boot + MySQL** y consumo de **API externa en pesos chilenos (CLP)**.

## Arquitectura del Proyecto

1. **App Móvil Android (`app/`)**:
   - **UI**: Jetpack Compose Material 3 con 7 pantallas (Login + Biometría, Catálogo, Detalle de Producto, Registrar Movimiento + Escáner CameraX/ML Kit, Alertas de Bajo Stock, Historial de Movimientos, Panel Admin).
   - **Arquitectura**: MVVM con `StateFlow`, `RepositorioInventario` y clientes Retrofit desacoplados.
   - **API Externa (CLP)**: Consume `https://mindicador.cl/api` para mostrar **UF** y **UTM** en pesos chilenos (CLP) y calcular equivalencias de inventario sin interferir con los microservicios propios.
2. **Backend de Microservicios (`backend/`)**:
   - **`ms-inventario` (MySQL `inventario_db`)**: CRUD completo de Productos (`GET/POST/PUT/DELETE /api/v1/productos`), Categorías (`/api/v1/categorias`) y Movimientos (`/api/v1/movimientos` con actualización transaccional de stock).
     - **Despliegue Cloud (Railway HTTPS)**: `https://inventariomovil-production.up.railway.app/api/v1/`
   - **`ms-usuarios` (MySQL `usuarios_db`)**: Autenticación (`POST /api/v1/auth/login`) y gestión de usuarios (`/api/v1/usuarios`).
     - **Despliegue Cloud (Railway HTTPS)**: `https://ms-usuarios-production-0397ba84.up.railway.app/api/v1/`

## Firma Digital y Generación de APK Release

1. El keystore de firma se ubica en `app/inventario-release.jks` (alias `inventario_key`).
2. Copiar `keystore.properties.example` como `keystore.properties` con las contraseñas del keystore.
3. Generar el APK firmado desde Android Studio (**Build → Generate Signed App Bundle / APK... → APK → release**) o mediante `./gradlew assembleRelease`.

## Cómo Ejecutar el Backend (Spring Boot + MySQL)

### Opción recomendada (Todo en Docker: MySQL + ambos microservicios)
```bash
cd backend
./gradlew bootJar
docker compose up -d --build
```
- **MySQL 8**: `localhost:3307` (`root` / `root`, bases `inventario_db` y `usuarios_db`)
- **`ms-inventario`**: `http://localhost:8080/api/v1/productos`
- **`ms-usuarios`**: `http://localhost:8081/api/v1/usuarios`

### Opción alternativa (MySQL local en puerto `3306`)
Ejecutar `backend/sql/init_mysql.sql` en MySQL Workbench y levantar ambos servicios indicando `MYSQL_PORT=3306` y `MYSQL_PASSWORD`:
```bash
cd backend
./gradlew :ms-inventario:bootRun
./gradlew :ms-usuarios:bootRun
```

## Pruebas Unitarias y Cobertura (JaCoCo)

- **Backend**:
  ```bash
  cd backend
  ./gradlew test
  ```
- **App Android + Reporte de Cobertura JaCoCo (≥ 80% lógica)**:
  ```bash
  ./gradlew jacocoTestReport
  ```
  El reporte HTML se genera en `app/build/reports/jacoco/jacocoTestReport/html/index.html`.

## Credenciales de Prueba

| Usuario | Correo | Contraseña | Rol |
| :--- | :--- | :--- | :--- |
| `cbodega` | `carlos.bodega@digitaltotal.cl` | `bodega123` | Bodega |
| `aventas` | `ana.ventas@digitaltotal.cl` | `ventas123` | Ventas (solo consulta) |
| `msupervisor` | `mariano.sup@digitaltotal.cl` | `super123` | Supervisor |
| `eadmin` | `elena.admin@digitaltotal.cl` | `admin123` | Administrador |

