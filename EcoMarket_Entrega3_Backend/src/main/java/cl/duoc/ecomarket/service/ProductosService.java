package cl.duoc.ecomarket.service;

import cl.duoc.ecomarket.model.Producto;
import cl.duoc.ecomarket.repository.RepositorioCategorias;
import cl.duoc.ecomarket.repository.RepositorioProductos;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductosService {
    private final RepositorioProductos repositorio;
    private final RepositorioCategorias categorias;

    public ProductosService(RepositorioProductos repositorio, RepositorioCategorias categorias) {
        this.repositorio = repositorio;
        this.categorias = categorias;
    }

    public List<Producto> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Producto buscar(int id) {
        return repositorio.findProductoById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public Producto crear(Producto producto) {
        validar(producto);
        if (repositorio.existsByCodigoIgnoreCase(producto.getCodigo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        if (producto.getId() <= 0) {
            producto.setId(repositorio.findTopByOrderByIdDesc().map(p -> p.getId() + 1).orElse(1));
        }
        if (repositorio.findProductoById(producto.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El identificador ya existe");
        }
        return repositorio.save(producto);
    }

    public Producto actualizar(int id, Producto datos) {
        Producto actual = buscar(id);
        validar(datos);
        if (repositorio.existsByCodigoIgnoreCaseAndIdNot(datos.getCodigo(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        actual.setCodigo(datos.getCodigo());
        actual.setNombre(datos.getNombre());
        actual.setDescripcion(datos.getDescripcion());
        actual.setPrecio(datos.getPrecio());
        actual.setStock(datos.getStock());
        actual.setStockCritico(datos.getStockCritico());
        actual.setCategoria(datos.getCategoria());
        actual.setCategoriaId(datos.getCategoriaId());
        actual.setImagen(datos.getImagen());
        actual.setOferta(datos.isOferta());
        actual.setDescuento(datos.isOferta() ? datos.getDescuento() : 0);
        return repositorio.save(actual);
    }

    public void eliminar(int id) {
        repositorio.delete(buscar(id));
    }

    private void validar(Producto producto) {
        if (producto.getCodigo() == null || producto.getCodigo().trim().length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El codigo es obligatorio");
        }
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (producto.getPrecio() < 0 || producto.getStock() < 0 || producto.getStockCritico() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Precio y stock deben ser valores positivos");
        }
        if (producto.getDescuento() < 0 || producto.getDescuento() > 90) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El descuento debe estar entre 0 y 90");
        }
        var categoria = producto.getCategoria() == null ? java.util.Optional.<cl.duoc.ecomarket.model.Categoria>empty()
                : categorias.findByNombreIgnoreCase(producto.getCategoria().trim());
        if (categoria.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una categoria existente");
        }
        producto.setCategoriaId(categoria.get().getId());
        producto.setCodigo(producto.getCodigo().trim().toUpperCase());
        producto.setNombre(producto.getNombre().trim());
        producto.setCategoria(producto.getCategoria().trim());
        if (producto.getImagen() == null || producto.getImagen().isBlank()) {
            producto.setImagen("/images/botella.webp");
        }
    }
}
