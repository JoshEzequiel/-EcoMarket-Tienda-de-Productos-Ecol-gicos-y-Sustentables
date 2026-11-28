const API_URL = (import.meta.env.VITE_API_URL || "").replace(/\/$/, "");

export function guardarToken(token) {
  localStorage.setItem("eco2_token", token);
}

export function obtenerToken() {
  return localStorage.getItem("eco2_token");
}

export function eliminarToken() {
  localStorage.removeItem("eco2_token");
}

export async function apiFetch(ruta, opciones = {}) {
  const token = obtenerToken();
  const cabeceras = { ...opciones.headers };

  if (opciones.body && !(opciones.body instanceof FormData)) {
    cabeceras["Content-Type"] = "application/json";
  }
  if (token) {
    cabeceras.Authorization = `Bearer ${token}`;
  }

  const respuesta = await fetch(`${API_URL}${ruta}`, {
    ...opciones,
    headers: cabeceras,
  });

  const texto = await respuesta.text();
  let datos = null;
  if (texto) {
    try {
      datos = JSON.parse(texto);
    } catch {
      datos = texto;
    }
  }

  if (!respuesta.ok) {
    const mensaje = datos?.detail || datos?.message || datos?.mensaje || datos;
    throw new Error(typeof mensaje === "string" ? mensaje : "Ocurrio un error en la solicitud.");
  }

  return datos;
}

export function enviarJson(ruta, metodo, datos) {
  return apiFetch(ruta, {
    method: metodo,
    body: JSON.stringify(datos),
  });
}
