package cl.duoc.ecomarket.service;

import cl.duoc.ecomarket.model.Categoria;
import cl.duoc.ecomarket.model.Producto;
import cl.duoc.ecomarket.repository.RepositorioCategorias;
import cl.duoc.ecomarket.repository.RepositorioProductos;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriasService {
    private final RepositorioCategorias repositorio;
    private final RepositorioProductos productos;

    public CategoriasService(RepositorioCategorias repositorio, RepositorioProductos productos) {
        this.repositorio = repositorio;
        this.productos = productos;
    }

    public List<String> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.ASC, "nombre"))
                .stream().map(Categoria::getNombre).toList();
    }

    public Categoria crear(String nombre) {
        String limpio = validarNombre(nombre);
        if (repositorio.existsByNombreIgnoreCase(limpio)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoria ya existe");
        }
        int id = repositorio.findTopByOrderByIdDesc().map(c -> c.getId() + 1).orElse(1);
        return repositorio.save(new Categoria(id, limpio));
    }

    public Categoria renombrar(String nombreActual, String nombreNuevo) {
        Categoria categoria = repositorio.findByNombreIgnoreCase(nombreActual)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria no encontrada"));
        String nuevo = validarNombre(nombreNuevo);
        if (!categoria.getNombre().equalsIgnoreCase(nuevo) && repositorio.existsByNombreIgnoreCase(nuevo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoria ya existe");
        }
        String anterior = categoria.getNombre();
        categoria.setNombre(nuevo);
        Categoria guardada = repositorio.save(categoria);
        List<Producto> lista = productos.findAll();
        for (Producto producto : lista) {
            if (producto.getCategoria() != null && producto.getCategoria().equalsIgnoreCase(anterior)) {
                producto.setCategoria(nuevo);
                productos.save(producto);
            }
        }
        return guardada;
    }

    public void eliminar(String nombre) {
        Categoria categoria = repositorio.findByNombreIgnoreCase(nombre)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria no encontrada"));
        boolean tieneProductos = productos.findAll().stream()
                .anyMatch(p -> p.getCategoria() != null && p.getCategoria().equalsIgnoreCase(categoria.getNombre()));
        if (tieneProductos) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes eliminar una categoria con productos");
        }
        repositorio.delete(categoria);
    }

    private String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de categoria es obligatorio");
        }
        return nombre.trim();
    }
}
