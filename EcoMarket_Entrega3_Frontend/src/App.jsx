import { Routes, Route, Navigate, useLocation } from "react-router-dom";
import Header from "./components/Header";
import Footer from "./components/Footer";
import Inicio from "./pages/Inicio";
import Productos from "./pages/Productos";
import DetalleProducto from "./pages/DetalleProducto";
import Categorias from "./pages/Categorias";
import Nosotros from "./pages/Nosotros";
import Blog from "./pages/Blog";
import Contacto from "./pages/Contacto";
import Login from "./pages/Login";
import Registro from "./pages/Registro";
import Carrito from "./pages/Carrito";
import Checkout from "./pages/Checkout";
import ResultadoCompra from "./pages/ResultadoCompra";
import AdminLayout from "./pages/admin/AdminLayout";
import AdminInicio from "./pages/admin/AdminInicio";
import AdminProductos from "./pages/admin/AdminProductos";
import AdminProductoForm from "./pages/admin/AdminProductoForm";
import AdminUsuarios from "./pages/admin/AdminUsuarios";
import AdminUsuarioForm from "./pages/admin/AdminUsuarioForm";
import AdminCategorias from "./pages/admin/AdminCategorias";
import AdminPedidos from "./pages/admin/AdminPedidos";
import AdminPedidoDetalle from "./pages/admin/AdminPedidoDetalle";
import AdminReportes from "./pages/admin/AdminReportes";
import AdminPerfil from "./pages/admin/AdminPerfil";
import { useTienda } from "./context/TiendaContext";


function AvisoApi() {
  const { errorApi } = useTienda();
  if (!errorApi) return null;
  return <div className="container pt-3"><div className="alert alert-warning" role="alert">No se pudo completar una consulta al backend: {errorApi}</div></div>;
}

function Proteccion({ children }) {
  const { sesion, cargandoSesion } = useTienda();
  const ubicacion = useLocation();

  if (cargandoSesion) return <main className="container py-5">Comprobando sesion...</main>;
  if (!sesion) return <Navigate to="/login" replace />;
  if (sesion.rol === "Administrador") return children;

  const permitido = ubicacion.pathname === "/admin/productos"
    || ubicacion.pathname === "/admin/pedidos"
    || /^\/admin\/pedidos\/\d+$/.test(ubicacion.pathname);
  if (sesion.rol === "Vendedor" && permitido) return children;
  return <Navigate to={sesion.rol === "Vendedor" ? "/admin/productos" : "/"} replace />;
}


function CheckoutProteccion({ children }) {
  const { sesion, cargandoSesion } = useTienda();
  const ubicacion = useLocation();
  if (cargandoSesion) return <main className="container py-5">Comprobando sesion...</main>;
  if (!sesion) return <Navigate to="/login" state={{ from: ubicacion.pathname }} replace />;
  if (!["Cliente", "Administrador"].includes(sesion.rol)) return <Navigate to="/admin/productos" replace />;
  return children;
}

function InicioAdmin() {
  const { sesion } = useTienda();
  return sesion?.rol === "Vendedor" ? <Navigate to="/admin/productos" replace /> : <AdminInicio />;
}

export default function App() {
  return (
    <>
      <Header />
      <AvisoApi />
      <Routes>
        <Route path="/" element={<Inicio />} />
        <Route path="/productos" element={<Productos />} />
        <Route path="/productos/:id" element={<DetalleProducto />} />
        <Route path="/categorias" element={<Categorias />} />
        <Route path="/ofertas" element={<Productos soloOfertas />} />
        <Route path="/nosotros" element={<Nosotros />} />
        <Route path="/blog" element={<Blog />} />
        <Route path="/blog/:slug" element={<Blog />} />
        <Route path="/contacto" element={<Contacto />} />
        <Route path="/login" element={<Login />} />
        <Route path="/registro" element={<Registro />} />
        <Route path="/carrito" element={<Carrito />} />
        <Route path="/checkout" element={<CheckoutProteccion><Checkout /></CheckoutProteccion>} />
        <Route path="/compra/:tipo" element={<ResultadoCompra />} />
        <Route path="/admin" element={<Proteccion><AdminLayout /></Proteccion>}>
          <Route index element={<InicioAdmin />} />
          <Route path="productos" element={<AdminProductos />} />
          <Route path="productos/nuevo" element={<AdminProductoForm />} />
          <Route path="productos/editar/:id" element={<AdminProductoForm />} />
          <Route path="usuarios" element={<AdminUsuarios />} />
          <Route path="usuarios/nuevo" element={<AdminUsuarioForm />} />
          <Route path="usuarios/editar/:id" element={<AdminUsuarioForm />} />
          <Route path="categorias" element={<AdminCategorias />} />
          <Route path="pedidos" element={<AdminPedidos />} />
          <Route path="pedidos/:id" element={<AdminPedidoDetalle />} />
          <Route path="reportes" element={<AdminReportes />} />
          <Route path="perfil" element={<AdminPerfil />} />
        </Route>
        <Route path="*" element={<main className="container py-5"><h1>Pagina no encontrada</h1><a href="/">Volver al inicio</a></main>} />
      </Routes>
      <Footer />
    </>
  );
}
