# EcoMarket - Tienda de Productos Ecologicos y Sustentables

**Desarrollo Fullstack II | Duoc UC | Evaluacion Parcial 3**

## Descripcion del proyecto

EcoMarket es una aplicacion web de comercio electronico orientada a la venta de productos ecologicos y sustentables. Su objetivo es facilitar el acceso a este tipo de productos y contar con un sistema que permita administrar el catalogo, el inventario, los usuarios y los pedidos de la tienda.

En esta tercera entrega se integra el frontend desarrollado en React con un backend en Spring Boot y una base de datos MongoDB Atlas. De esta manera, los datos del catalogo y las operaciones principales del sistema se gestionan mediante una API REST y se almacenan de forma persistente en la base de datos.

## Funcionalidades principales

- Catalogo de productos con busqueda, categorias, ofertas y detalle de cada producto.
- Registro de clientes e inicio de sesion.
- Carrito de compras y aplicacion de cupones de descuento.
- Simulacion de compras con resultado aprobado o rechazado.
- Registro de boletas y actualizacion del stock en compras aprobadas.
- Panel administrativo para gestionar productos, categorias y usuarios, consultar pedidos y visualizar reportes.
- Control de acceso a las funcionalidades segun el rol del usuario.

## Tecnologias utilizadas

| Tecnologia | Uso en el proyecto |
| --- | --- |
| React 18 | Desarrollo de la interfaz mediante componentes reutilizables. |
| JavaScript | Logica del frontend, validaciones y consumo de la API REST. |
| HTML, CSS y Bootstrap 5 | Estructura, estilos y diseno responsivo de la tienda. |
| React Router | Navegacion entre paginas y proteccion de rutas. |
| Vite | Entorno de desarrollo y conexion mediante proxy con el backend. |
| Java 17 | Lenguaje y version objetivo del backend. |
| Spring Boot | Desarrollo de la API REST y logica de negocio. |
| Spring Data MongoDB | Acceso a los documentos de la base de datos. |
| MongoDB Atlas | Almacenamiento persistente de la informacion en la nube. |
| Spring Security y JWT | Autenticacion y autorizacion segun los roles. |
| BCrypt | Almacenamiento de contrasenas mediante hash. |
| Swagger / OpenAPI | Documentacion y consulta de los endpoints de la API. |
| Maven | Gestion de dependencias del backend. |
| Jasmine y Karma | Pruebas unitarias del frontend. |

## Arquitectura del sistema

El proyecto utiliza una arquitectura cliente-servidor, separando la interfaz de usuario, la logica de negocio y el almacenamiento de datos.

```mermaid
flowchart LR
    U[Usuario] --> F[Frontend React]
    F <-->|API REST - JSON| B[Backend Spring Boot]
    B <-->|Spring Data MongoDB| D[(MongoDB Atlas)]
```

### Frontend

El frontend contiene las paginas de la tienda y el panel administrativo. Utiliza componentes reutilizables y React Router para la navegacion. El contexto `TiendaContext` permite compartir informacion como el carrito, los productos y la sesion entre los componentes.

Los archivos de `src/services` se encargan de realizar las solicitudes HTTP al backend mediante Fetch. El carrito, el cupon y el token de sesion se conservan en `localStorage` para mantener esta informacion al recargar la pagina.

### Backend

El backend recibe las solicitudes del frontend, valida la informacion, aplica las reglas de negocio y realiza las operaciones en MongoDB. Su estructura se organiza por capas:

| Capa | Responsabilidad |
| --- | --- |
| Controller | Recibe las solicitudes HTTP y entrega las respuestas de la API. |
| Service | Contiene las validaciones y la logica de negocio. |
| Repository | Realiza las operaciones de acceso a MongoDB. |
| Model | Define la estructura de los documentos. |
| DTO | Define los datos utilizados en determinadas solicitudes y respuestas. |
| Security | Gestiona los tokens JWT y el acceso a los recursos protegidos. |
| Config | Contiene la configuracion de seguridad y la carga de datos iniciales. |

## Funcionamiento del sistema

Cuando un usuario ingresa a la tienda, React solicita el catalogo y las categorias al backend. Spring Boot consulta MongoDB y devuelve la informacion en formato JSON para mostrarla en la interfaz.

Al iniciar sesion, el backend valida las credenciales del usuario y genera un token JWT. Este token se utiliza en las solicitudes protegidas para identificar al usuario y comprobar sus permisos.

Durante una compra, el frontend envia los productos seleccionados y los datos del cliente al backend. La logica de negocio calcula los montos y descuentos, valida el stock para las compras aprobadas y registra la boleta en MongoDB. Si la compra es aprobada, tambien se descuentan las unidades correspondientes del inventario.

El pago es una simulacion academica y no se encuentra integrado con una pasarela de pagos real.

## Roles del sistema

| Rol | Funcionalidades |
| --- | --- |
| Administrador | Gestion de productos, categorias y usuarios; consulta de pedidos y reportes administrativos. |
| Vendedor | Consulta de productos y pedidos, sin permisos de modificacion administrativa. |
| Cliente | Registro, inicio de sesion, navegacion por el catalogo y realizacion de compras simuladas. |

## Base de datos

EcoMarket utiliza MongoDB Atlas, una base de datos NoSQL que almacena informacion mediante documentos. Las principales colecciones del sistema son:

| Coleccion | Informacion almacenada |
| --- | --- |
| `productos` | Codigo, nombre, descripcion, precio, stock, categoria, imagen y descuentos. |
| `categorias` | Categorias utilizadas para organizar el catalogo. |
| `usuarios` | Informacion de los usuarios, credenciales protegidas mediante hash y roles. |
| `boletas` | Datos del cliente, detalle de productos, montos, fecha y estado de la compra. |

## Integracion mediante API REST

La comunicacion entre el frontend y el backend se realiza mediante solicitudes HTTP bajo la ruta `/api/v1`.

| Recurso | Funcion |
| --- | --- |
| `/api/v1/productos` | Consulta y gestion de productos. |
| `/api/v1/categorias` | Consulta y gestion de categorias. |
| `/api/v1/usuarios` | Administracion de usuarios. |
| `/api/v1/auth` | Registro, autenticacion y consulta de sesion. |
| `/api/v1/boletas` | Registro, consulta y gestion de boletas. |

Se utilizan los metodos HTTP `GET`, `POST`, `PUT` y `DELETE`, segun la operacion y los permisos definidos en el backend. La API se encuentra documentada mediante Swagger.

## Organizacion del repositorio

| Carpeta | Contenido |
| --- | --- |
| [EcoMarket_Entrega3_Frontend](./EcoMarket_Entrega3_Frontend) | Interfaz de la tienda, panel administrativo, servicios y pruebas unitarias. |
| [EcoMarket_Entrega3_Backend](./EcoMarket_Entrega3_Backend) | API REST, logica de negocio, seguridad y conexion con MongoDB. |
| [Documentacion](./Documentacion) | Especificacion de requisitos, documentacion de APIs, manual de usuario y modelo de datos. |

## Integrantes

- Joshua Rios
- Carlos Colonia

**Duoc UC - Ingenieria en Informatica**
