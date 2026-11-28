package cl.duoc.ecomarket.controller;

import cl.duoc.ecomarket.dto.CategoriaRequest;
import cl.duoc.ecomarket.model.Categoria;
import cl.duoc.ecomarket.service.CategoriasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorias", description = "Categorias de productos")
public class CategoriasController {
    private final CategoriasService servicio;

    public CategoriasController(CategoriasService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar categorias")
    public List<String> listar() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear categoria", security = @SecurityRequirement(name = "bearerAuth"))
    public Categoria crear(@RequestBody CategoriaRequest datos) {
        return servicio.crear(datos.getNombre());
    }

    @PutMapping("/{nombre}")
    @Operation(summary = "Renombrar categoria", security = @SecurityRequirement(name = "bearerAuth"))
    public Categoria renombrar(@PathVariable String nombre, @RequestBody CategoriaRequest datos) {
        return servicio.renombrar(nombre, datos.getNombre());
    }

    @DeleteMapping("/{nombre}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar categoria", security = @SecurityRequirement(name = "bearerAuth"))
    public void eliminar(@PathVariable String nombre) {
        servicio.eliminar(nombre);
    }
}
