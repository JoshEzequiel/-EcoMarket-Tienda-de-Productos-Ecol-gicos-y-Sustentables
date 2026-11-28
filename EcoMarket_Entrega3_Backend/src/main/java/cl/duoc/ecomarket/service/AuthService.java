package cl.duoc.ecomarket.service;

import cl.duoc.ecomarket.dto.AuthResponse;
import cl.duoc.ecomarket.model.Usuario;
import cl.duoc.ecomarket.repository.RepositorioUsuarios;
import cl.duoc.ecomarket.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final RepositorioUsuarios usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(RepositorioUsuarios usuarios, PasswordEncoder encoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public AuthResponse ingresar(String email, String password) {
        if (email == null || password == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos");
        }
        Usuario usuario = usuarios.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos"));
        if (!encoder.matches(password, usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos");
        }
        return new AuthResponse(jwtService.generarToken(usuario), usuario);
    }
}
