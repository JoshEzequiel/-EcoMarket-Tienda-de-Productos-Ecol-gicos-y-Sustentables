import { apiFetch, enviarJson } from "./api";

export const listarProductos = () => apiFetch("/api/v1/productos");
export const buscarProducto = (id) => apiFetch(`/api/v1/productos/${id}`);
export const crearProductoApi = (datos) => enviarJson("/api/v1/productos", "POST", datos);
export const editarProductoApi = (id, datos) => enviarJson(`/api/v1/productos/${id}`, "PUT", datos);
export const eliminarProductoApi = (id) => apiFetch(`/api/v1/productos/${id}`, { method: "DELETE" });
