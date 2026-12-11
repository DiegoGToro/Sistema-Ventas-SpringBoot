# Sistema-Ventas-SpringBoot
GitHub Sistema de Ventas Hecho con la Tecnología Springboot mediante maven.
Utiliza Java, HTML, CSS y una base de datos, en este caso MYSQL

# Descripción General
El Sistema de Ventas es una aplicación de Spring Boot que permite gestionar la venta de productos de manera eficiente. La aplicación cuenta con una base de datos MySQL y utiliza Java, HTML, CSS y Spring Boot para su implementación.

# Requisitos Previos
Para ejecutar el sistema, se requieren las siguientes herramientas y software:
- Java 17
- Maven
- MySQL 8

# Configuración de Base de Datos
La configuración de la base de datos se realiza mediante el archivo `application.properties`. El archivo contiene las siguientes configuraciones:
- `server.port`: Puerto por defecto para la aplicación.
- `spring.datasource.url`: URL de la base de datos MySQL.
- `spring.datasource.username` y `spring.datasource.password`: Credenciales de acceso a la base de datos.
- `spring.jpa.hibernate.ddl-auto`: Configuración de la creación de la base de datos.
- `spring.jpa.show-MySQL`: Configuración para mostrar la consulta SQL.

# Instrucciones para Ejecutar el Proyecto
Para ejecutar el proyecto, se puede utilizar el comando `./mvnw spring-boot:run`. Esto iniciará la aplicación y la hará disponible en el puerto especificado en el archivo `application.properties`.

# Tabla de Endpoints y Vistas Principales
La aplicación cuenta con los siguientes endpoints y vistas principales:
- **Login**: Permite al usuario iniciar sesión en la aplicación.
- **Administradores**: Permite al administrador gestionar la base de datos y realizar acciones administrativas.
- **Usuarios**: Permite al usuario gestionar su cuenta y realizar acciones de usuario.
- **Proveedores**: Permite al proveedor gestionar su cuenta y realizar acciones de proveedor.
- **Productos**: Permite al usuario buscar y gestionar productos.
- **Ventas**: Permite al usuario realizar ventas y gestionar la lista de ventas.
