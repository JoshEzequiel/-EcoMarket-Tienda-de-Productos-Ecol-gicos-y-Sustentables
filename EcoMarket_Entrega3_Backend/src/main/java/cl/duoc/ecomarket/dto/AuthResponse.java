package cl.duoc.ecomarket.dto;

import cl.duoc.ecomarket.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Usuario usuario;
}
