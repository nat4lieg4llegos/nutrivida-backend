# NutriVida — Backend (Spring Boot)

API REST de la Clínica Nutricional NutriVida para gestionar **productos** (planes nutricionales), **clientes** (pacientes) y **ventas**.

**Asignatura:** DSY1104 Desarrollo Fullstack II
**Integrantes:** Natalie Gallegos, Renato Le Fort

## Tecnologías

| Herramienta | Uso |
| :--- | :--- |
| Java 21 + Spring Boot 4 | Backend y API REST |
| Spring Data JPA + MySQL (XAMPP) | Persistencia de datos |
| Lombok | Getters, setters y constructores de las entidades |
| Flyway | Migraciones y versiones de la base de datos |
| Springdoc OpenAPI (Swagger) | Documentación de los servicios REST |
| Spring HATEOAS | Enlaces en los GET por id |
| Spring Security + JJWT + BCrypt | Autenticación con token JWT, roles ADMIN/USER y contraseñas cifradas |
| JUnit + DataFaker | Pruebas unitarias con datos generados |

## Cómo ejecutar

1. Abrir **XAMPP** e iniciar **MySQL** (usuario `root`, sin contraseña).
2. Abrir el proyecto en IntelliJ y esperar a que Maven descargue las dependencias.
3. Ejecutar la clase `NutrividaBackendApplication`.
4. La API queda disponible en `http://localhost:8080`.

No es necesario crear la base de datos a mano: la conexión usa `createDatabaseIfNotExist=true` y **Flyway** crea las tablas y carga los datos de prueba al iniciar.

## Base de datos (Flyway)

Las migraciones están en `src/main/resources/db/migration`:

| Versión | Archivo | Qué hace |
| :--- | :--- | :--- |
| V1 | `V1__crea_tabla_productos.sql` | Crea la tabla `productos` |
| V2 | `V2__inserta_productos.sql` | Inserta los 4 planes nutricionales |
| V3 | `V3__crea_tabla_clientes.sql` | Crea la tabla `clientes` |
| V4 | `V4__inserta_clientes.sql` | Inserta 3 clientes de prueba |
| V5 | `V5__crea_tabla_ventas.sql` | Crea la tabla `ventas` |
| V6 | `V6__inserta_ventas.sql` | Inserta 3 ventas de prueba |
| V7 | `V7__crea_tabla_usuarios.sql` | Crea la tabla `usuarios` (usuario, contraseña cifrada y rol) |
| V8 | `V8__inserta_usuarios.sql` | Inserta los usuarios `admin` (ADMIN) y `cliente` (USER) |

Flyway registra las migraciones aplicadas en la tabla `flyway_schema_history`. Hibernate no modifica las tablas (`spring.jpa.hibernate.ddl-auto=none`).

### Script SQL (alternativa manual)

`database/nutrivida_db.sql` crea la base `nutrivida_db` con las 4 tablas y sus datos, con el mismo contenido que V1 a V8. Solo hace falta si se quiere crear la base a mano en phpMyAdmin (pestaña **Importar**). Si la base se crea con este script, al arrancar el backend Flyway la registra como versión 8 (`spring.flyway.baseline-version=8`) y no vuelve a ejecutar las migraciones.

## Conexión con el frontend React (CORS)

El frontend **Nutrivida2.0** (React + Vite, `http://localhost:5173`) consume esta API con axios.

- `config/CorsConfig.java` permite peticiones a `/api/**` desde `http://localhost:5173` con los métodos GET, POST, PUT, DELETE y OPTIONS.
- `SecurityConfig` deja pasar las peticiones `OPTIONS` (preflight del navegador) sin token.

Orden para probar todo junto: MySQL en XAMPP → este backend → `npm run dev` en el frontend.

## Documentación (Swagger)

Con la aplicación corriendo, abrir:

**http://localhost:8080/swagger-ui/index.html**

Ahí se ven y se pueden probar todos los endpoints, agrupados en Productos, Clientes, Ventas y Autenticación.

## Endpoints

| Método | Ruta | Descripción | Acceso |
| :--- | :--- | :--- | :--- |
| POST | `/api/v1/auth/login` | Inicia sesión y entrega el token JWT con el rol | Público |
| POST | `/api/v1/auth/registro` | Registra un paciente con rol USER | Público |
| GET | `/api/v1/productos` | Lista todos los productos | Público |
| GET | `/api/v1/productos/{id}` | Busca un producto (con enlaces HATEOAS) | Público |
| POST | `/api/v1/productos` | Crea un producto | **ADMIN** |
| PUT | `/api/v1/productos/{id}` | Actualiza un producto | **ADMIN** |
| DELETE | `/api/v1/productos/{id}` | Elimina un producto | **ADMIN** |
| GET, POST, PUT, DELETE | `/api/v1/clientes/**` | CRUD de clientes (datos personales de los pacientes) | **ADMIN** |
| POST | `/api/v1/ventas` | Registra una venta | **ADMIN** o **USER** |
| GET, PUT, DELETE | `/api/v1/ventas/**` | Consultar, editar y eliminar ventas | **ADMIN** |

### Códigos de respuesta

| Código | Cuándo |
| :--- | :--- |
| 200 | Consulta o actualización correcta |
| 201 | Registro creado |
| 204 | Lista vacía o registro eliminado |
| 401 | Falta el token, es inválido o el login es incorrecto |
| 403 | El token es válido, pero el rol no tiene permiso (por ejemplo, USER intentando crear un producto) |
| 409 | Registro con un usuario que ya existe |
| 404 | El id no existe |

## Autenticación JWT

### Usuarios y roles

Los usuarios están en la tabla `usuarios` (separada de `clientes`) con la contraseña cifrada con **BCrypt**.

| Usuario | Contraseña | Rol | Qué puede hacer |
| :--- | :--- | :--- | :--- |
| admin | admin | ADMIN | Todo: CRUD de productos, clientes y ventas |
| cliente | cliente | USER | Ver el catálogo y registrar ventas |

Los pacientes que se registran desde el frontend (`POST /api/v1/auth/registro`) quedan con rol USER.

### Cómo usar el token

1. Hacer `POST /api/v1/auth/login` con:
   ```json
   {
     "usuario": "admin",
     "password": "admin"
   }
   ```
2. La respuesta entrega el token (válido por 1 hora) y el rol:
   ```json
   {
     "token": "eyJhbGciOiJIUzM4NCJ9...",
     "usuario": "admin",
     "rol": "ADMIN"
   }
   ```
3. Enviar el token en las peticiones protegidas con el header:
   ```
   Authorization: Bearer <token>
   ```
   En Swagger: presionar **Authorize**, pegar solo el token (sin "Bearer") y presionar **Authorize → Close**.

### Cómo funciona

- `AuthController` recibe el login, `UsuarioService` busca el usuario en la tabla `usuarios` y compara la contraseña con BCrypt (`passwordEncoder.matches`).
- `JwtUtil` genera el token con el usuario y el **rol** (claim `rol`), firmado con la clave `jwt.secret`.
- `JwtFilter` revisa el header `Authorization` en cada petición, valida el token y le entrega a Spring Security el rol como `ROLE_ADMIN` o `ROLE_USER`.
- `SecurityConfig` define qué rutas son públicas y qué rol exige cada una (`hasRole("ADMIN")`, `hasAnyRole("ADMIN", "USER")`). Sin token responde 401; con un rol sin permiso, 403.

> La clave secreta del token está en `application.properties` con fines académicos. En un ambiente real debe ir en una variable de entorno.

## Pruebas

Ocho pruebas unitarias con **JUnit** y **DataFaker** que siguen el patrón **AAA** (Arrange, Act, Assert). Están en `src/test/java/cl/duoc/nutrivida_backend`:

- `ProductoTest`: registrar producto y actualizar su precio.
- `ClienteTest`: registrar cliente y actualizar su peso.
- `VentaTest`: registrar venta (cálculo del total) y asignar forma de pago.
- `UsuarioTest`: registrar un usuario USER y cifrar la contraseña con BCrypt.

Para ejecutarlas en IntelliJ: abrir la clase y presionar ▶ junto al nombre. El detalle de cada caso está en [`TESTING_PLAN.md`](TESTING_PLAN.md).

## Documentación del proyecto

- [ERS revisión 3.1 (IEEE 830)](docs/ERS_NutriVida_v3.1.pdf): requisitos funcionales y no funcionales, arquitectura, roles y endpoints.
- [Manual de usuario](docs/Manual_Usuario_NutriVida.pdf): uso de la plataforma para visitante, paciente y administrador.
- [Plan de pruebas (Excel, 43 casos)](docs/Plan_de_Pruebas_NutriVida.xlsx)
- [Detalle de las pruebas JUnit](TESTING_PLAN.md)
- [Script SQL de la base de datos](database/nutrivida_db.sql)
- Tablero Trello: https://trello.com/b/12pzSrmG/full-2
- Frontend React: https://github.com/nat4lieg4llegos/Nutrivida2.0

## Estructura

```
src/main/java/cl/duoc/nutrivida_backend/
├── config/        SwaggerConfig, SecurityConfig, CorsConfig
├── controller/    ProductoController, ClienteController, VentaController, AuthController
├── model/         Producto, Cliente, Venta, Usuario, LoginRequest
├── repository/    ProductoRepository, ClienteRepository, VentaRepository, UsuarioRepository
├── security/      JwtUtil, JwtFilter
├── service/       ProductoService, ClienteService, VentaService, UsuarioService
└── NutrividaBackendApplication.java

src/main/resources/
├── application.properties
└── db/migration/  V1 a V8 (Flyway)

src/test/java/cl/duoc/nutrivida_backend/
└── ProductoTest, ClienteTest, VentaTest, UsuarioTest

docs/
├── ERS_NutriVida_v3.1.pdf
├── Manual_Usuario_NutriVida.pdf
└── Plan_de_Pruebas_NutriVida.xlsx
```
