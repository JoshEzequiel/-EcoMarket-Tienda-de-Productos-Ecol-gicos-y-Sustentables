import { apiFetch, enviarJson } from "./api";

export const listarCategorias = () => apiFetch("/api/v1/categorias");
export const crearCategoriaApi = (nombre) => enviarJson("/api/v1/categorias", "POST", { nombre });
export const renombrarCategoriaApi = (anterior, nombre) => enviarJson(`/api/v1/categorias/${encodeURIComponent(anterior)}`, "PUT", { nombre });
export const eliminarCategoriaApi = (nombre) => apiFetch(`/api/v1/categorias/${encodeURIComponent(nombre)}`, { method: "DELETE" });
