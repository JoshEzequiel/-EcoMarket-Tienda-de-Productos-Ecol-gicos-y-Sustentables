# EcoMarket - Backend

Backend de EcoMarket desarrollado con Java 17, Spring Boot y MongoDB. Mantiene la estructura utilizada en clases: Model, Repository, Service y Controller.

## Requisitos

- JDK 17 o superior.
- MongoDB Atlas o MongoDB local.
- MongoDB Compass para revisar las colecciones.

## Configurar MongoDB Atlas

1. En Atlas crea un usuario de base de datos.
2. Autoriza tu IP en Network Access.
3. Copia la cadena de conexión del clúster.
4. En PowerShell configura la variable antes de iniciar Spring Boot:

```powershell
$env:MONGODB_URI="mongodb+srv://USUARIO:CLAVE@TU-CLUSTER.mongodb.net/catalogo?retryWrites=true&w=majority"
```

La contraseña debe estar codificada para URL si contiene caracteres especiales. No guardes la cadena real en GitHub.

MongoDB Compass puede conectarse usando la misma cadena de Atlas. La base de datos utilizada por el proyecto se llama `catalogo`.

Si no se define `MONGODB_URI`, el proyecto intenta conectarse a MongoDB local en `mongodb://localhost:27017/catalogo`.

## Ejecutar el backend

Desde esta carpeta, en Windows puedes ejecutar el script. Te pedira la cadena de Atlas si no esta configurada:

```powershell
.\iniciar-backend.ps1
```

Tambien puedes iniciar directamente con ` .\mvnw.cmd spring-boot:run ` si ya configuraste `MONGODB_URI`.

El servidor inicia en `http://localhost:8081`.

## Swagger

- Swagger UI: http://localhost:8081/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8081/v3/api-docs

Los endpoints protegidos permiten ingresar el JWT desde el botón **Authorize** pegando solamente el token, sin escribir `Bearer`.

## Cuentas iniciales

Cuando las colecciones de usuarios no contienen estas cuentas, el proyecto las crea al iniciar:

| Rol | Correo | Clave |
|---|---|---|
| Administrador | admin@ecomarket.cl | Admin123 |
| Vendedor | ventas@ecomarket.cl | Ventas123 |

Los clientes se registran desde el frontend. Las claves se guardan usando BCrypt.

## Datos iniciales

Si las colecciones `productos` y `categorias` están vacías, el backend carga los doce productos y las cinco categorías iniciales de EcoMarket. Los datos se guardan en MongoDB y se mantienen después de reiniciar la aplicación.

## Endpoints principales

| Recurso | Operaciones |
|---|---|
| `/api/v1/productos` | GET, GET por ID, POST, PUT y DELETE |
| `/api/v1/categorias` | GET, POST, PUT y DELETE |
| `/api/v1/usuarios` | GET, POST, PUT y DELETE (Administrador) |
| `/api/v1/auth` | Registro, login y consulta de sesión |
| `/api/v1/boletas` | Crear, listar, consultar, actualizar estado y eliminar |

## Roles

- Administrador: acceso a todas las funciones administrativas.
- Vendedor: puede consultar productos y órdenes.
- Cliente: puede utilizar las funciones de la tienda.

El token JWT se mantiene en el frontend para conservar la sesión al recargar la página. Para este proyecto académico se utiliza `localStorage`.
