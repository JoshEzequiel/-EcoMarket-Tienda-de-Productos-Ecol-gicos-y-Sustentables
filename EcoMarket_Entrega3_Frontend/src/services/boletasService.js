import { apiFetch, enviarJson } from "./api";

export const listarBoletas = () => apiFetch("/api/v1/boletas");
export const buscarBoleta = (id) => apiFetch(`/api/v1/boletas/${id}`);
export const crearBoleta = (datos) => enviarJson("/api/v1/boletas", "POST", datos);
export const cambiarEstadoBoleta = (id, estado) => enviarJson(`/api/v1/boletas/${id}/estado`, "PUT", { estado });
export const eliminarBoleta = (id) => apiFetch(`/api/v1/boletas/${id}`, { method: "DELETE" });
