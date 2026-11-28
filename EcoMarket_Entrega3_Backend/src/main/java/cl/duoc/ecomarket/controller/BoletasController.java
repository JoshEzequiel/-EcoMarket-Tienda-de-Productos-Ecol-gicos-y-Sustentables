package cl.duoc.ecomarket.controller;

import cl.duoc.ecomarket.dto.BoletaRequest;
import cl.duoc.ecomarket.dto.EstadoBoletaRequest;
import cl.duoc.ecomarket.model.Boleta;
import cl.duoc.ecomarket.service.BoletasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas", description = "Compras y ordenes de EcoMarket")
public class BoletasController {
    private final BoletasService servicio;

    public BoletasController(BoletasService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar boletas", description = "Disponible para Administrador y Vendedor", security = @SecurityRequirement(name = "bearerAuth"))
    public List<Boleta> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar detalle de una boleta", security = @SecurityRequirement(name = "bearerAuth"))
    public Boleta buscar(@PathVariable int id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una compra simulada")
    public Boleta crear(@RequestBody BoletaRequest datos, Authentication authentication) {
        return servicio.crear(datos, authentication.getName());
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de una boleta", security = @SecurityRequirement(name = "bearerAuth"))
    public Boleta actualizarEstado(@PathVariable int id, @RequestBody EstadoBoletaRequest datos) {
        return servicio.actualizarEstado(id, datos.getEstado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una boleta", security = @SecurityRequirement(name = "bearerAuth"))
    public void eliminar(@PathVariable int id) {
        servicio.eliminar(id);
    }
}
