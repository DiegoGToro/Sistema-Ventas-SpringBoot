# Sistema de Ventas — Spring Boot

Aplicación web de gestión de ventas e inventario desarrollada con **Java 17**, **Spring Boot 3.0.6**, **Spring Data JPA / Hibernate**, **Thymeleaf**, **Jakarta Validation**, **OpenPDF** y **MySQL 8**.

---

## Arquitectura del Proyecto

```text
src/main/java/com/miempresa/tecnologiaventas/com/tecnologiaventas/
├── Controller/        # Controladores MVC (Login, Inicio, Admin, Usuario, Proveedor, Producto, Venta, GlobalExceptionHandler)
├── Service/           # Capa de negocio transaccional (ProductoService, OrdenService y sus implementaciones)
├── MOdels/
│   ├── Entity/        # Entidades JPA con validaciones Jakarta (Usuario, Proveedor, Producto, Orden, DetalleOrden, ContactoInfo)
│   └── Dao/           # Acceso a datos con EntityManager (InterfaceCRUD e implementaciones)
└── TecnologiaVentasApplication.java
```

---

## 1. Instalación desde cero (si no tienes ninguna dependencia)

Si partes desde una computadora limpia, solo necesitas instalar **3 requisitos**: **Git**, **Java 17 (JDK)** y **MySQL 8**.
> **Nota sobre Maven:** **No necesitas instalar Maven manualmente.** El proyecto incluye **Maven Wrapper** (`./mvnw` en Linux/macOS y `mvnw.cmd` en Windows), que descarga automáticamente la versión exacta de Maven y todas las librerías del `pom.xml`.

### A. Instalar Git y Java 17 (JDK)

* **Arch Linux / CachyOS / Manjaro:**
  ```bash
  sudo pacman -Syu git jdk17-openjdk
  sudo archlinux-java set java-17-openjdk
  ```
* **Ubuntu / Debian / Mint:**
  ```bash
  sudo apt update
  sudo apt install -y git openjdk-17-jdk
  ```
* **Windows (PowerShell con `winget`):**
  ```powershell
  winget install --id Git.Git -e
  winget install --id EclipseAdoptium.Temurin.17.JDK -e
  ```

Verifica que Java 17 quedó activo:
```bash
java -version
# Debe mostrar openjdk version "17.x.x"
```

### B. Instalar y arrancar MySQL 8

Elige la opción que prefieras:

* **Opción 1 — Rápida con Docker (recomendada para desarrollo):**
  ```bash
  docker run -d --name mysql-ventas \
    -e MYSQL_ROOT_PASSWORD=root \
    -e MYSQL_DATABASE=sistemaventas \
    -p 3306:3306 \
    mysql:8
  ```
* **Opción 2 — Instalación local:**
  * **Arch / CachyOS (MariaDB compatible con MySQL):**
    ```bash
    sudo pacman -S mariadb
    sudo mariadb-install-db --user=mysql --basedir=/usr --datadir=/var/lib/mysql
    sudo systemctl enable --now mariadb
    ```
  * **Ubuntu / Debian:**
    ```bash
    sudo apt install -y mysql-server
    sudo systemctl enable --now mysql
    ```
  * **Windows:** Instala [MySQL Community Server 8](https://dev.mysql.com/downloads/installer/) (o XAMPP) y asegúrate de iniciar el servicio en el puerto `3306`.

  Si usaste instalación local, crea la base de datos:
  ```sql
  CREATE DATABASE IF NOT EXISTS sistemaventas;
  ```

---

## 2. Clonar el proyecto y configurar la base de datos

```bash
git clone <URL-DE-TU-REPOSITORIO>
cd Sistema-Ventas-SpringBoot
```

Revisa las credenciales en `src/main/resources/application.properties`:

```properties
server.port=8090

spring.datasource.url=jdbc:mysql://localhost:3306/sistemaventas
spring.datasource.username=root
spring.datasource.password=root

# En desarrollo usa 'update' para conservar tus datos entre reinicios
# (actualmente está en 'create-drop', que recrea las tablas al iniciar y las borra al detener)
spring.jpa.hibernate.ddl-auto=create-drop
```

> **Consejo:** Si quieres que los productos, clientes y ventas **no se borren** cada vez que reinicias la app, cambia `spring.jpa.hibernate.ddl-auto=create-drop` por `spring.jpa.hibernate.ddl-auto=update`.

---

## 3. Descargar dependencias y ejecutar el proyecto

### En Linux / macOS

1. Da permisos de ejecución al Maven Wrapper (solo la primera vez):
   ```bash
   chmod +x ./mvnw
   ```
2. Descarga todas las dependencias definidas en `pom.xml` y verifica que compila:
   ```bash
   ./mvnw dependency:resolve
   ./mvnw test-compile
   ```
3. Arranca la aplicación:
   ```bash
   ./mvnw spring-boot:run
   ```

### En Windows (PowerShell o CMD)

```powershell
.\mvnw.cmd dependency:resolve
.\mvnw.cmd test-compile
.\mvnw.cmd spring-boot:run
```

### Empaquetar como `.jar` ejecutable (opcional)

```bash
./mvnw clean package -DskipTests
java -jar target/tecnologia-ventas-0.0.1-SNAPSHOT.jar
```

Una vez iniciada, abre en tu navegador:
**http://localhost:8090/**

---

## 4. Endpoints y Vistas Principales

| Módulo | Método | Ruta | Descripción |
| :--- | :--- | :--- | :--- |
| **Autenticación** | `GET` / `POST` | `/` , `/Login` | Pantalla e inicio de sesión |
| **Inicio** | `GET` | `/General/Inicio` | Panel principal |
| **Administradores** | `GET` / `POST` | `/CRUDs/AdminListar`, `/CRUDs/AdminForm`, `/CRUDs/AdminForm/{id}`, `/CRUDs/eliminarAdministrador/{id}` | CRUD de administradores |
| **Usuarios** | `GET` / `POST` | `/CRUDs/UsuarioListar`, `/InicioSesion/RegistrarUsuario`, `/InicioSesion/RegistrarUsuario/{id}`, `/CRUDs/eliminarUsuario/{id}` | CRUD de usuarios/clientes |
| **Proveedores** | `GET` / `POST` | `/CRUDs/ProveedorListar`, `/InicioSesion/ProveedorRegistrar`, `/InicioSesion/ProveedorRegistrar/{id}`, `/CRUDs/eliminarProveedor/{id}` | CRUD de proveedores |
| **Productos** | `GET` / `POST` | `/CRUDs/ProductoListar`, `/CRUDs/ProductoForm`, `/CRUDs/ProductoForm/{id}`, `/CRUDs/eliminarProducto/{id}` | CRUD de productos e inventario |
| **Ventas** | `GET` / `POST` | `/VentaForm`, `/CRUDs/VentaForm`, `/CRUDs/agregarProducto`, `/CRUDs/guardarVenta` | Carrito de venta, cálculo de totales y registro transaccional con descuento de stock |

---

## 5. Solución de problemas comunes

* **`Permission denied: ./mvnw` (Linux/macOS):** ejecuta `chmod +x ./mvnw` o corre `sh ./mvnw spring-boot:run`.
* **Error de conexión a MySQL (`Communications link failure`):** verifica que MySQL esté corriendo en `localhost:3306`, que exista la base de datos `sistemaventas` y que `username`/`password` en `application.properties` coincidan.
* **Puerto `8090` ocupado:** cambia `server.port` en `src/main/resources/application.properties` (por ejemplo a `8080`).
