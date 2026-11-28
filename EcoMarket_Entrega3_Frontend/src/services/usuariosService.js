import { apiFetch, enviarJson } from "./api";

export const listarUsuarios = () => apiFetch("/api/v1/usuarios");
export const crearUsuarioApi = (datos) => enviarJson("/api/v1/usuarios", "POST", datos);
export const editarUsuarioApi = (id, datos) => enviarJson(`/api/v1/usuarios/${id}`, "PUT", datos);
export const eliminarUsuarioApi = (id) => apiFetch(`/api/v1/usuarios/${id}`, { method: "DELETE" });
