import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { useTienda } from "../../context/TiendaContext";

const vacio = {
  codigo: "", nombre: "", descripcion: "", precio: 0, stock: 0,
  stockCritico: 0, categoria: "", imagen: "/images/botella.webp",
  oferta: false, descuento: 0,
};

const imagenes = [
  "botella.webp", "shampoo.webp", "bolsa.jpg", "cafe.jpg", "cepillo.jpg",
  "cuaderno.jpeg", "polera.jpg", "granola.webp", "solar.jpg", "vela.webp",
  "jabon.webp", "mochila.jpg",
];

export default function AdminProductoForm() {
  const { id } = useParams();
  const editar = Boolean(id);
  const { productos, categorias, crearProducto, editarProducto, sesion, cargandoProductos } = useTienda();
  const encontrado = editar ? productos.find((p) => p.id === Number(id)) : null;
  const [datos, setDatos] = useState(vacio);
  const [error, setError] = useState("");
  const [enviando, setEnviando] = useState(false);
  const navegar = useNavigate();

  useEffect(() => setDatos(encontrado ? { ...encontrado } : vacio), [id, productos]);

  if (sesion?.rol !== "Administrador") return <p className="alert alert-warning">No tienes permiso para modificar productos.</p>;
  if (editar && cargandoProductos) return <p>Cargando producto...</p>;
  if (editar && !encontrado) return <p>Producto no encontrado.</p>;

  const campos = [
    ["codigo", "Codigo de producto", "text"], ["nombre", "Nombre", "text"],
    ["descripcion", "Descripcion", "text"], ["precio", "Precio", "number"],
    ["stock", "Stock", "number"], ["stockCritico", "Stock critico", "number"],
  ];

  async function enviar(e) {
    e.preventDefault();
    if (!datos.codigo.trim() || datos.codigo.trim().length < 3 || !datos.nombre.trim() || !datos.categoria
      || !Number.isInteger(Number(datos.precio)) || Number(datos.precio) < 0
      || !Number.isInteger(Number(datos.stock)) || Number(datos.stock) < 0
      || !Number.isInteger(Number(datos.stockCritico)) || Number(datos.stockCritico) < 0
      || (datos.oferta && (!Number.isInteger(Number(datos.descuento)) || datos.descuento < 0 || datos.descuento > 90))) {
      setError("Revisa los campos obligatorios y los valores numericos.");
      return;
    }
    if (productos.some((p) => p.codigo.toLowerCase() === datos.codigo.trim().toLowerCase() && p.id !== Number(id))) {
      setError("Este codigo ya existe.");
      return;
    }
    const nuevo = {
      ...datos,
      precio: Number(datos.precio),
      stock: Number(datos.stock),
      stockCritico: Number(datos.stockCritico),
      descuento: datos.oferta ? Number(datos.descuento) : 0,
    };
    setError("");
    setEnviando(true);
    try {
      if (editar) await editarProducto(Number(id), nuevo);
      else await crearProducto(nuevo);
      navegar("/admin/productos");
    } catch (error) {
      setError(error.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <>
      <div className="admin-titulo"><span>ADMINISTRACION</span><h1>{editar ? "Editar producto" : "Nuevo producto"}</h1></div>
      <div className="panel-blanco formulario-admin">
        <form onSubmit={enviar}>
          <div className="row g-3">
            {campos.map(([clave, nombre, tipo]) => (
              <div className="col-md-6" key={clave}>
                <label className="form-label" htmlFor={"p-" + clave}>{nombre}</label>
                <input id={"p-" + clave} className="form-control" type={tipo} min={tipo === "number" ? 0 : undefined}
                  step="1" value={datos[clave]} onChange={(e) => setDatos({ ...datos, [clave]: tipo === "number" ? e.target.value : e.target.value })} />
              </div>
            ))}
            <div className="col-md-6">
              <label className="form-label" htmlFor="p-categoria">Categoria</label>
              <select className="form-select" id="p-categoria" value={datos.categoria} onChange={(e) => setDatos({ ...datos, categoria: e.target.value })}>
                <option value="">Seleccionar</option>
                {categorias.map((c) => <option key={c}>{c}</option>)}
              </select>
            </div>
            <div className="col-md-6">
              <label htmlFor="p-imagen" className="form-label">Imagen del producto</label>
              <select id="p-imagen" className="form-select" value={datos.imagen} onChange={(e) => setDatos({ ...datos, imagen: e.target.value })}>
                {imagenes.map((nombre) => <option value={`/images/${nombre}`} key={nombre}>{nombre}</option>)}
              </select>
            </div>
            <div className="col-md-6">
              <label className="form-label" htmlFor="p-oferta">En oferta?</label>
              <select id="p-oferta" className="form-select" value={String(datos.oferta)} onChange={(e) => setDatos({ ...datos, oferta: e.target.value === "true" })}>
                <option value="false">No</option><option value="true">Si</option>
              </select>
            </div>
            {datos.oferta && <div className="col-md-6">
              <label className="form-label" htmlFor="p-descuento">Descuento (%)</label>
              <input id="p-descuento" className="form-control" type="number" min="0" max="90" step="1" value={datos.descuento} onChange={(e) => setDatos({ ...datos, descuento: e.target.value })} />
            </div>}
          </div>
          {error && <div className="alert alert-danger mt-3" role="alert">{error}</div>}
          <div className="d-flex gap-2 mt-4">
            <button className="boton-verde" disabled={enviando}>{enviando ? "Guardando..." : "Guardar producto"}</button>
            <Link className="boton-outline" to="/admin/productos">Cancelar</Link>
          </div>
        </form>
      </div>
    </>
  );
}
