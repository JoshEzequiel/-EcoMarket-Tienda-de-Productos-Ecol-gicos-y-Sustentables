import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { useTienda } from "../../context/TiendaContext";
import { validarRegistro, validarCorreo } from "../../utils/tienda";

const vacio = {
  run: "", nombre: "", apellido: "", email: "", region: "",
  comuna: "", direccion: "", password: "", rol: "Cliente",
};

export default function AdminUsuarioForm() {
  const { id } = useParams();
  const { usuarios, sesion, crearUsuario, editarUsuario, cargandoUsuarios } = useTienda();
  const encontrado = id ? usuarios.find((u) => u.id === Number(id)) : null;
  const [datos, setDatos] = useState(vacio);
  const [error, setError] = useState("");
  const [enviando, setEnviando] = useState(false);
  const navegar = useNavigate();

  useEffect(() => setDatos(encontrado ? { ...encontrado, password: "" } : vacio), [id, usuarios]);

  if (sesion?.rol !== "Administrador") return <p className="alert alert-warning">Acceso solo para administrador.</p>;
  if (id && cargandoUsuarios) return <p>Cargando usuario...</p>;
  if (id && !encontrado) return <p>Usuario no encontrado.</p>;

  async function enviar(e) {
    e.preventDefault();
    const datosValidar = { ...datos, password: id && !datos.password ? "1234" : datos.password };
    const errores = validarRegistro(datosValidar);
    if (Object.keys(errores).length) {
      setError(Object.values(errores)[0]);
      return;
    }
    if (!validarCorreo(datos.email)) {
      setError("Correo incorrecto.");
      return;
    }
    if (usuarios.some((u) => u.email.toLowerCase() === datos.email.toLowerCase() && u.id !== Number(id))) {
      setError("El correo ya existe.");
      return;
    }
    if (usuarios.some((u) => u.run.replace(/\W/g, "") === datos.run.replace(/\W/g, "") && u.id !== Number(id))) {
      setError("El RUN ya existe.");
      return;
    }
    setError("");
    setEnviando(true);
    try {
      if (id) await editarUsuario(Number(id), datos);
      else await crearUsuario(datos);
      navegar("/admin/usuarios");
    } catch (error) {
      setError(error.message);
    } finally {
      setEnviando(false);
    }
  }

  const campos = [
    ["run", "RUN"], ["nombre", "Nombre"], ["apellido", "Apellido"],
    ["email", "Correo"], ["password", id ? "Nueva clave (opcional)" : "Clave"],
    ["region", "Region"], ["comuna", "Comuna"], ["direccion", "Direccion"],
  ];

  return (
    <>
      <div className="admin-titulo"><span>ADMINISTRACION</span><h1>{id ? "Editar usuario" : "Nuevo usuario"}</h1></div>
      <div className="panel-blanco formulario-admin">
        <form onSubmit={enviar} noValidate>
          <div className="row g-3">
            {campos.map(([clave, titulo]) => (
              <div className="col-md-6" key={clave}>
                <label className="form-label" htmlFor={"u-" + clave}>{titulo}</label>
                <input id={"u-" + clave} className="form-control" type={clave === "password" ? "password" : "text"}
                  value={datos[clave] || ""} onChange={(e) => setDatos({ ...datos, [clave]: e.target.value })} />
              </div>
            ))}
            <div className="col-md-6">
              <label className="form-label" htmlFor="u-rol">Rol</label>
              <select id="u-rol" className="form-select" value={datos.rol} onChange={(e) => setDatos({ ...datos, rol: e.target.value })}>
                <option>Cliente</option><option>Vendedor</option><option>Administrador</option>
              </select>
            </div>
          </div>
          {error && <div className="alert alert-danger mt-3" role="alert">{error}</div>}
          <div className="d-flex gap-2 mt-4">
            <button className="boton-verde" disabled={enviando}>{enviando ? "Guardando..." : "Guardar usuario"}</button>
            <Link className="boton-outline" to="/admin/usuarios">Cancelar</Link>
          </div>
        </form>
      </div>
    </>
  );
}
