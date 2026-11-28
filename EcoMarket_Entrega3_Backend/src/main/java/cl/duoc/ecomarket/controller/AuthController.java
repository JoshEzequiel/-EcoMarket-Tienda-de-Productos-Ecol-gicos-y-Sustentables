package cl.duoc.ecomarket.controller;

import cl.duoc.ecomarket.dto.AuthResponse;
import cl.duoc.ecomarket.dto.LoginRequest;
import cl.duoc.ecomarket.model.Usuario;
import cl.duoc.ecomarket.service.AuthService;
import cl.duoc.ecomarket.service.UsuariosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticacion", description = "Registro e inicio de sesion")
public class AuthController {
    private final AuthService authService;
    private final UsuariosService usuariosService;

    public AuthController(AuthService authService, UsuariosService usuariosService) {
        this.authService = authService;
        this.usuariosService = usuariosService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion y obtener JWT")
    public AuthResponse login(@RequestBody LoginRequest datos) {
        return authService.ingresar(datos.getEmail(), datos.getPassword());
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cliente")
    public Usuario registro(@RequestBody Usuario usuario) {
        return usuariosService.registrar(usuario);
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener el usuario de la sesion actual", security = @SecurityRequirement(name = "bearerAuth"))
    public Usuario actual(Authentication authentication) {
        return usuariosService.buscarPorEmail(authentication.getName());
    }
}
