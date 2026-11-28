package cl.duoc.ecomarket.service;

import cl.duoc.ecomarket.dto.BoletaRequest;
import cl.duoc.ecomarket.model.Boleta;
import cl.duoc.ecomarket.model.Producto;
import cl.duoc.ecomarket.repository.RepositorioBoletas;
import cl.duoc.ecomarket.repository.RepositorioProductos;
import cl.duoc.ecomarket.repository.RepositorioUsuarios;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class BoletasService {
    private final RepositorioBoletas repositorio;
    private final RepositorioProductos productos;
    private final RepositorioUsuarios usuarios;

    public BoletasService(RepositorioBoletas repositorio, RepositorioProductos productos, RepositorioUsuarios usuarios) {
        this.repositorio = repositorio;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    public List<Boleta> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.DESC, "fecha"));
    }

    public Boleta buscar(int id) {
        return repositorio.findBoletaById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada"));
    }

    public Boleta crear(BoletaRequest datos, String emailUsuario) {
        validarCliente(datos.getCliente());
        if (datos.getItems() == null || datos.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La compra no tiene productos");
        }

        List<Boleta.DetalleBoleta> detalle = new ArrayList<>();
        List<Producto> productosComprados = new ArrayList<>();
        int subtotal = 0;

        for (BoletaRequest.ItemRequest item : datos.getItems()) {
            if (item.getCantidad() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor a cero");
            }
            Producto producto = productos.findProductoById(item.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + item.getId()));
            if (datos.isAprobado() && producto.getStock() < item.getCantidad()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "No hay stock suficiente para " + producto.getNombre());
            }
            int precio = producto.isOferta()
                    ? (int) Math.round(producto.getPrecio() * (1 - producto.getDescuento() / 100.0))
                    : producto.getPrecio();
            subtotal += precio * item.getCantidad();

            Boleta.DetalleBoleta linea = new Boleta.DetalleBoleta();
            linea.setId(producto.getId());
            linea.setNombre(producto.getNombre());
            linea.setImagen(producto.getImagen());
            linea.setPrecio(precio);
            linea.setCantidad(item.getCantidad());
            detalle.add(linea);
            productosComprados.add(producto);
        }

        int descuento = "ECO10".equalsIgnoreCase(datos.getCupon() == null ? "" : datos.getCupon().trim())
                ? (int) Math.round(subtotal * 0.10)
                : 0;

        Boleta boleta = new Boleta();
        boleta.setId(repositorio.findTopByOrderByIdDesc().map(b -> b.getId() + 1).orElse(1));
        var usuario = usuarios.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesion no es valida"));
        boleta.setUsuarioId(usuario.getId());
        boleta.setUsuarioEmail(usuario.getEmail());
        boleta.setFecha(Instant.now());
        boleta.setCliente(convertirCliente(datos.getCliente()));
        boleta.setItems(detalle);
        boleta.setSubtotal(subtotal);
        boleta.setDescuento(descuento);
        boleta.setTotal(subtotal - descuento);
        boleta.setEstado(datos.isAprobado() ? "Aprobada" : "Rechazada");
        boleta.setCupon(datos.getCupon());

        if (datos.isAprobado()) {
            for (int i = 0; i < productosComprados.size(); i++) {
                Producto producto = productosComprados.get(i);
                producto.setStock(producto.getStock() - datos.getItems().get(i).getCantidad());
                productos.save(producto);
            }
        }
        return repositorio.save(boleta);
    }

    public Boleta actualizarEstado(int id, String estado) {
        Boleta boleta = buscar(id);
        if (estado == null || !List.of("En preparacion", "Entregada", "Anulada").contains(estado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado no es valido");
        }
        if (boleta.getEstado().equals("Rechazada") || boleta.getEstado().equals("Anulada")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La boleta no permite cambiar su estado");
        }
        if (estado.equals("Anulada")) {
            for (Boleta.DetalleBoleta item : boleta.getItems()) {
                productos.findProductoById(item.getId()).ifPresent(producto -> {
                    producto.setStock(producto.getStock() + item.getCantidad());
                    productos.save(producto);
                });
            }
        }
        boleta.setEstado(estado);
        return repositorio.save(boleta);
    }

    public void eliminar(int id) {
        repositorio.delete(buscar(id));
    }

    private void validarCliente(BoletaRequest.DatosCliente cliente) {
        if (cliente == null || vacio(cliente.getNombre()) || vacio(cliente.getApellido())
                || vacio(cliente.getEmail()) || !cliente.getEmail().contains("@")
                || vacio(cliente.getDireccion()) || vacio(cliente.getRegion()) || vacio(cliente.getComuna())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completa los datos del cliente y entrega");
        }
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private Boleta.DatosCliente convertirCliente(BoletaRequest.DatosCliente datos) {
        Boleta.DatosCliente cliente = new Boleta.DatosCliente();
        cliente.setNombre(datos.getNombre().trim());
        cliente.setApellido(datos.getApellido().trim());
        cliente.setEmail(datos.getEmail().trim().toLowerCase());
        cliente.setDireccion(datos.getDireccion().trim());
        cliente.setRegion(datos.getRegion().trim());
        cliente.setComuna(datos.getComuna().trim());
        cliente.setInstrucciones(datos.getInstrucciones());
        return cliente;
    }
}
