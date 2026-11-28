import { apiFetch, enviarJson, guardarToken, eliminarToken } from "./api";

export async function iniciarSesionApi(email, password) {
  const respuesta = await enviarJson("/api/v1/auth/login", "POST", { email, password });
  guardarToken(respuesta.token);
  return respuesta.usuario;
}

export const registrarUsuarioApi = (datos) => enviarJson("/api/v1/auth/registro", "POST", datos);
export const obtenerSesionApi = () => apiFetch("/api/v1/auth/me");
export { eliminarToken };
