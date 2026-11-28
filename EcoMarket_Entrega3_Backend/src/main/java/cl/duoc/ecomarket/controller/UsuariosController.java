package cl.duoc.ecomarket.controller;

import cl.duoc.ecomarket.model.Usuario;
import cl.duoc.ecomarket.service.UsuariosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Administracion de usuarios")
public class UsuariosController {
    private final UsuariosService servicio;

    public UsuariosController(UsuariosService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios", security = @SecurityRequirement(name = "bearerAuth"))
    public List<Usuario> listar() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear usuario", security = @SecurityRequirement(name = "bearerAuth"))
    public Usuario crear(@RequestBody Usuario usuario) {
        return servicio.crear(usuario);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario", security = @SecurityRequirement(name = "bearerAuth"))
    public Usuario actualizar(@PathVariable int id, @RequestBody Usuario usuario) {
        return servicio.actualizar(id, usuario);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar usuario", security = @SecurityRequirement(name = "bearerAuth"))
    public void eliminar(@PathVariable int id, Authentication authentication) {
        servicio.eliminar(id, authentication.getName());
    }
}
