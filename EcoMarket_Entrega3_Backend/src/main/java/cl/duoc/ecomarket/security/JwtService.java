package cl.duoc.ecomarket.security;

import cl.duoc.ecomarket.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long duracion;

    public JwtService(
            @Value("${app.jwt.secret}") String secreto,
            @Value("${app.jwt.expiration}") long duracion) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto));
        this.duracion = duracion;
    }

    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("id", usuario.getId())
                .claim("rol", usuario.getRol())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracion))
                .signWith(key)
                .compact();
    }

    public Claims obtenerDatos(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
    }

    public boolean esValido(String token) {
        try {
            obtenerDatos(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
