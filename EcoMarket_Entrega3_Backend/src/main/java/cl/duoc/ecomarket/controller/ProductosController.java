package cl.duoc.ecomarket.controller;

import cl.duoc.ecomarket.model.Producto;
import cl.duoc.ecomarket.service.ProductosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catalogo de EcoMarket")
public class ProductosController {
    private final ProductosService servicio;

    public ProductosController(ProductosService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar productos")
    public List<Producto> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar producto por identificador")
    public Producto buscar(@PathVariable int id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear producto", description = "Disponible para Administrador", security = @SecurityRequirement(name = "bearerAuth"))
    public Producto crear(@RequestBody Producto producto) {
        return servicio.crear(producto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto", security = @SecurityRequirement(name = "bearerAuth"))
    public Producto actualizar(@PathVariable int id, @RequestBody Producto producto) {
        return servicio.actualizar(id, producto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar producto", security = @SecurityRequirement(name = "bearerAuth"))
    public void eliminar(@PathVariable int id) {
        servicio.eliminar(id);
    }
}
