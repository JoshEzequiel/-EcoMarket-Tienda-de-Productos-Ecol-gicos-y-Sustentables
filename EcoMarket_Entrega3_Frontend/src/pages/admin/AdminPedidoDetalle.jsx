import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { buscarBoleta } from "../../services/boletasService";
import { formatearPesos } from "../../utils/tienda";
import { useTienda } from "../../context/TiendaContext";

export default function AdminPedidoDetalle() {
  const { id } = useParams();
  const { pedidos, sesion } = useTienda();
  const [pedido, setPedido] = useState(pedidos.find((p) => p.id === Number(id)) || null);
  const [error, setError] = useState("");

  useEffect(() => {
    buscarBoleta(id).then(setPedido).catch((e) => setError(e.message));
  }, [id]);

  if (!sesion || !["Administrador", "Vendedor"].includes(sesion.rol)) return <p>Sin permiso.</p>;
  if (error) return <div className="panel-blanco"><p className="alert alert-danger">{error}</p><Link to="/admin/pedidos">Volver a ordenes</Link></div>;
  if (!pedido) return <p>Cargando orden...</p>;

  return (
    <>
      <div className="admin-titulo"><span>VENTAS</span><h1>Orden #{pedido.id}</h1></div>
      <div className="panel-blanco">
        <p><b>Fecha:</b> {new Date(pedido.fecha).toLocaleString("es-CL")}</p>
        <p><b>Estado:</b> {pedido.estado}</p>
        <p><b>Cliente:</b> {pedido.cliente.nombre} {pedido.cliente.apellido}</p>
        <p><b>Correo:</b> {pedido.cliente.email}</p>
        <p><b>Entrega:</b> {pedido.cliente.direccion}, {pedido.cliente.comuna}, {pedido.cliente.region}</p>
        <div className="table-responsive mt-4">
          <table className="table"><thead><tr><th>Producto</th><th>Precio</th><th>Cantidad</th><th>Total</th></tr></thead>
            <tbody>{pedido.items.map((item, i) => <tr key={i}><td>{item.nombre}</td><td>{formatearPesos(item.precio)}</td><td>{item.cantidad}</td><td>{formatearPesos(item.precio * item.cantidad)}</td></tr>)}</tbody>
          </table>
        </div>
        <p>Subtotal: {formatearPesos(pedido.subtotal)}</p>
        <p>Descuento: {formatearPesos(pedido.descuento)}</p>
        <h3>Total: {formatearPesos(pedido.total)}</h3>
        <Link className="boton-outline d-inline-block mt-3" to="/admin/pedidos">Volver a ordenes</Link>
      </div>
    </>
  );
}
