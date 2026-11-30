# CTRL/CHAOS — Backend

API REST para una tienda online de ropa, accesorios y calzado
de estilo alternativo, urbano, gamer y otaku.

Proyecto académico desarrollado para la asignatura Desarrollo
Full Stack II de Duoc UC.

## Tecnologías

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- Hibernate
- PostgreSQL
- Maven
- JWT
- Swagger / OpenAPI
- Docker
- Neon
- Render

## Funcionalidades

- Registro y autenticación de usuarios.
- Gestión de roles y permisos.
- Administración de usuarios y perfiles.
- Administración de categorías y subcategorías.
- CRUD de productos.
- Desactivación y reactivación de registros.
- Gestión de inventario por tallas.
- Creación y administración de pedidos.
- Control de transiciones de estados de pedidos.
- Descuento automático de inventario al realizar pedidos.
- Recuperación de inventario al cancelar pedidos.
- Gestión de regiones y comunas de Chile.
- Validación de datos y manejo de errores.

## Arquitectura

El backend utiliza una arquitectura por capas que permite
separar las responsabilidades de cada componente.

- Controllers: exposición de endpoints REST.
- Services: implementación de la lógica de negocio.
- Repositories: acceso a la base de datos.
- Entities: representación del modelo de datos.
- DTOs: transferencia de información.
- Security: autenticación y autorización.

## Infraestructura

Frontend React (Vercel)
→ API REST Spring Boot (Render)
→ PostgreSQL (Neon)

## Base de datos

La base de datos relacional utiliza PostgreSQL y se encuentra
alojada en Neon.

Los scripts de creación, configuración e inserción de datos
se encuentran en el directorio database/.

Hibernate valida el esquema existente mediante la
configuración ddl-auto=validate.

## Seguridad

- Contraseñas protegidas mediante BCrypt.
- Autenticación basada en JWT.
- Renovación de tokens de sesión.
- Cookies HttpOnly.
- Protección contra CSRF en operaciones de autenticación.
- Autorización mediante los roles ADMIN y USUARIO.
- Validación de permisos en el servidor.
- Configuración mediante variables de entorno.

Las credenciales, contraseñas y claves privadas no deben
publicarse en el repositorio.

## Ejecución local

Requisitos:

- Java 21.
- PostgreSQL.
- Variables de entorno configuradas.

Variables de conexión:

- DB_URL
- DB_USERNAME
- DB_PASSWORD

También deben configurarse las variables de seguridad
requeridas por la aplicación.

Ejecutar en Windows:

    .\mvnw.cmd spring-boot:run

Ejecutar en Linux:

    ./mvnw spring-boot:run

## Documentación de la API

Swagger permite consultar los endpoints, métodos HTTP,
parámetros y modelos de datos de la aplicación.

## Despliegue

El backend se encuentra desplegado en Render mediante
Docker y conectado a PostgreSQL en Neon.

## Enlaces

- Tienda: https://ctrlchaos-frontend.vercel.app
- Swagger: https://ctrlchaos-backend.onrender.com/swagger-ui/index.html
- Catálogo JSON: https://ctrlchaos-backend.onrender.com/api/productos
- Frontend: https://github.com/FP-MatiasN/void-market-frontend

## Desarrollo del backend

Francia Catalina Araya Aguilera.

Duoc UC — Desarrollo Full Stack II — 2026.