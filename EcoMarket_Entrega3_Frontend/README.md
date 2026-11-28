# EcoMarket - Frontend

Tienda EcoMarket desarrollada con React y Vite. Esta version consulta los datos del catalogo y las operaciones del sistema mediante la API REST del backend Spring Boot.

## Requisitos

- Node.js 20 o superior.
- Backend EcoMarket iniciado en el puerto 8081.

## Instalar dependencias

```powershell
npm install
```

## Ejecutar

```powershell
npm run dev
```

Vite inicia en `http://localhost:5173` y utiliza un proxy para enviar las rutas `/api` al backend `http://localhost:8081`.

## Compilar

```powershell
npm run build
```

## Cuentas iniciales

| Rol | Correo | Clave |
|---|---|---|
| Administrador | admin@ecomarket.cl | Admin123 |
| Vendedor | ventas@ecomarket.cl | Ventas123 |

También puedes crear cuentas de Cliente desde la pantalla de registro.

## Funcionamiento

- El catálogo, las categorías, los usuarios y las boletas se consultan desde Spring Boot.
- Los cambios administrativos se guardan en MongoDB Atlas.
- El carrito y el cupón se mantienen en `localStorage`.
- El inicio de sesión utiliza JWT y conserva el token en `localStorage` para mantener la sesión después de recargar.
- El vendedor solo puede entrar a la lista de productos y a las órdenes. El administrador tiene acceso al panel completo.

La URL de la API se puede definir con `VITE_API_URL`. Si se deja vacía, se utiliza el proxy de Vite configurado para el puerto 8081.
