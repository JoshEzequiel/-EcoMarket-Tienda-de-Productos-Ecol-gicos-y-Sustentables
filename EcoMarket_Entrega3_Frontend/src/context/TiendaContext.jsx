import { createContext, useContext, useEffect, useState } from "react";
import { leerDato, guardarDato } from "../data/almacenamiento";
import { resumenCarrito } from "../utils/tienda";
import { obtenerToken, eliminarToken } from "../services/api";
import { listarProductos, crearProductoApi, editarProductoApi, eliminarProductoApi } from "../services/productosService";
import { listarCategorias, crearCategoriaApi, renombrarCategoriaApi, eliminarCategoriaApi } from "../services/categoriasService";
import { iniciarSesionApi, registrarUsuarioApi, obtenerSesionApi } from "../services/authService";
import { listarUsuarios, crearUsuarioApi, editarUsuarioApi, eliminarUsuarioApi } from "../services/usuariosService";
import { listarBoletas, crearBoleta } from "../services/boletasService";

const TiendaContext = createContext(null);
export const useTienda = () => useContext(TiendaContext);

export function TiendaProvider({ children }) {
  const [productos, setProductos] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [usuarios, setUsuarios] = useState([]);
  const [pedidos, setPedidos] = useState([]);
  const [carrito, setCarrito] = useState(() => leerDato("eco2_carrito", []));
  const [cupon, setCupon] = useState(() => leerDato("eco2_cupon", ""));
  const [sesion, setSesion] = useState(() => obtenerToken() ? leerDato("eco2_sesion", null) : null);
  const [mensajes, setMensajes] = useState(() => leerDato("eco2_mensajes", []));
  const [ultimoResultado, setUltimoResultado] = useState(() => leerDato("eco2_resultado", null));
  const [cargandoProductos, setCargandoProductos] = useState(true);
  const [cargandoCategorias, setCargandoCategorias] = useState(true);
  const [cargandoUsuarios, setCargandoUsuarios] = useState(false);
  const [cargandoSesion, setCargandoSesion] = useState(Boolean(obtenerToken()));
  const [errorApi, setErrorApi] = useState("");

  async function refrescarProductos() {
    setCargandoProductos(true);
    try {
      const datos = await listarProductos();
      setProductos(datos);
      setErrorApi("");
    } catch (error) {
      setErrorApi(error.message);
    } finally {
      setCargandoProductos(false);
    }
  }

  async function refrescarCategorias() {
    setCargandoCategorias(true);
    try {
      setCategorias(await listarCategorias());
    } catch (error) {
      setErrorApi(error.message);
    } finally {
      setCargandoCategorias(false);
    }
  }

  async function refrescarUsuarios() {
    setCargandoUsuarios(true);
    try {
      setUsuarios(await listarUsuarios());
    } finally {
      setCargandoUsuarios(false);
    }
  }

  async function refrescarPedidos() {
    setPedidos(await listarBoletas());
  }

  useEffect(() => {
    refrescarProductos();
    refrescarCategorias();
  }, []);

  useEffect(() => {
    if (!obtenerToken()) {
      setCargandoSesion(false);
      return;
    }
    obtenerSesionApi()
      .then((usuario) => setSesion(usuario))
      .catch(() => {
        eliminarToken();
        setSesion(null);
      })
      .finally(() => setCargandoSesion(false));
  }, []);

  useEffect(() => guardarDato("eco2_sesion", sesion), [sesion]);
  useEffect(() => guardarDato("eco2_carrito", carrito), [carrito]);
  useEffect(() => guardarDato("eco2_cupon", cupon), [cupon]);
  useEffect(() => guardarDato("eco2_mensajes", mensajes), [mensajes]);
  useEffect(() => guardarDato("eco2_resultado", ultimoResultado), [ultimoResultado]);

  useEffect(() => {
    if (!sesion) {
      setUsuarios([]);
      setPedidos([]);
      return;
    }
    if (sesion.rol === "Administrador") {
      refrescarUsuarios().catch((error) => setErrorApi(error.message));
      refrescarPedidos().catch((error) => setErrorApi(error.message));
    } else if (sesion.rol === "Vendedor") {
      setUsuarios([]);
      refrescarPedidos().catch((error) => setErrorApi(error.message));
    } else {
      setUsuarios([]);
      setPedidos([]);
    }
  }, [sesion?.id, sesion?.rol]);

  useEffect(() => {
    if (cargandoProductos || errorApi) return;
    setCarrito((items) => items
      .filter((item) => productos.some((p) => p.id === item.id && p.stock > 0))
      .map((item) => {
        const producto = productos.find((p) => p.id === item.id);
        return { ...item, cantidad: Math.min(item.cantidad, producto.stock) };
      }));
  }, [productos, cargandoProductos]);

  function agregarCarrito(id) {
    const producto = productos.find((p) => p.id === id);
    if (!producto || producto.stock <= 0) return false;
    const actual = carrito.find((item) => item.id === id)?.cantidad || 0;
    if (actual >= producto.stock) return false;
    setCarrito((lista) => lista.some((item) => item.id === id)
      ? lista.map((item) => item.id === id ? { ...item, cantidad: item.cantidad + 1 } : item)
      : [...lista, { id, cantidad: 1 }]);
    return true;
  }

  function cambiarCantidad(id, cantidad) {
    const producto = productos.find((p) => p.id === id);
    const numero = Number(cantidad);
    if (!producto || !Number.isInteger(numero)) return;
    if (numero <= 0) {
      setCarrito((lista) => lista.filter((item) => item.id !== id));
      return;
    }
    setCarrito((lista) => lista.map((item) => item.id === id
      ? { ...item, cantidad: Math.min(numero, producto.stock) }
      : item));
  }

  async function iniciarSesion(email, clave) {
    const usuario = await iniciarSesionApi(email, clave);
    setSesion(usuario);
    return usuario;
  }

  async function registrarUsuario(datos) {
    return registrarUsuarioApi({ ...datos, rol: "Cliente" });
  }

  async function comprar(datos, aprobado) {
    if (!carrito.length) return null;
    const pedido = await crearBoleta({
      cliente: datos,
      items: carrito.map((item) => ({ id: item.id, cantidad: item.cantidad })),
      cupon,
      aprobado,
    });
    setUltimoResultado(pedido);
    if (aprobado) {
      setCarrito([]);
      setCupon("");
      await refrescarProductos();
    }
    if (sesion && ["Administrador", "Vendedor"].includes(sesion.rol)) {
      await refrescarPedidos();
    }
    return pedido;
  }

  async function crearProducto(datos) {
    const producto = await crearProductoApi(datos);
    await refrescarProductos();
    return producto;
  }

  async function editarProducto(id, datos) {
    const producto = await editarProductoApi(id, datos);
    await refrescarProductos();
    return producto;
  }

  async function eliminarProducto(id) {
    await eliminarProductoApi(id);
    await refrescarProductos();
  }

  async function crearUsuario(datos) {
    const usuario = await crearUsuarioApi(datos);
    await refrescarUsuarios();
    return usuario;
  }

  async function editarUsuario(id, datos) {
    const usuario = await editarUsuarioApi(id, datos);
    await refrescarUsuarios();
    if (sesion?.id === id) {
      if (sesion.email !== usuario.email || sesion.rol !== usuario.rol) {
        eliminarToken();
        setSesion(null);
      } else {
        setSesion(usuario);
      }
    }
    return usuario;
  }

  async function eliminarUsuario(id) {
    await eliminarUsuarioApi(id);
    await refrescarUsuarios();
  }

  async function agregarCategoria(nombre) {
    await crearCategoriaApi(nombre);
    await refrescarCategorias();
  }

  async function renombrarCategoria(anterior, nueva) {
    await renombrarCategoriaApi(anterior, nueva);
    await Promise.all([refrescarCategorias(), refrescarProductos()]);
  }

  async function quitarCategoria(nombre) {
    await eliminarCategoriaApi(nombre);
    await refrescarCategorias();
  }

  function cerrarSesion() {
    eliminarToken();
    localStorage.removeItem("eco2_sesion");
    setSesion(null);
  }

  const valor = {
    productos,
    usuarios,
    categorias,
    carrito,
    cupon,
    setCupon,
    sesion,
    pedidos,
    mensajes,
    ultimoResultado,
    cargandoProductos,
    cargandoCategorias,
    cargandoUsuarios,
    cargandoSesion,
    errorApi,
    resumen: resumenCarrito(carrito, productos, cupon),
    refrescarProductos,
    refrescarCategorias,
    refrescarUsuarios,
    refrescarPedidos,
    agregarCarrito,
    cambiarCantidad,
    quitarCarrito: (id) => setCarrito((lista) => lista.filter((item) => item.id !== id)),
    registrarUsuario,
    iniciarSesion,
    cerrarSesion,
    comprar,
    crearProducto,
    editarProducto,
    eliminarProducto,
    crearUsuario,
    editarUsuario,
    eliminarUsuario,
    agregarCategoria,
    quitarCategoria,
    renombrarCategoria,
    guardarMensaje: (datos) => setMensajes((lista) => [...lista, { ...datos, fecha: new Date().toISOString() }]),
    reiniciarDemo: () => {
      Object.keys(localStorage).filter((clave) => clave.startsWith("eco2_")).forEach((clave) => localStorage.removeItem(clave));
      window.location.assign("/");
    },
  };

  return <TiendaContext.Provider value={valor}>{children}</TiendaContext.Provider>;
}
