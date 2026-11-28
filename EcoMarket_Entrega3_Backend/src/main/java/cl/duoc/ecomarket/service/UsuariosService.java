package cl.duoc.ecomarket.service;

import cl.duoc.ecomarket.model.Usuario;
import cl.duoc.ecomarket.repository.RepositorioUsuarios;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuariosService {
    private final RepositorioUsuarios repositorio;
    private final PasswordEncoder encoder;

    public UsuariosService(RepositorioUsuarios repositorio, PasswordEncoder encoder) {
        this.repositorio = repositorio;
        this.encoder = encoder;
    }

    public List<Usuario> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Usuario buscarPorId(int id) {
        return repositorio.findUsuarioById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario buscarPorEmail(String email) {
        return repositorio.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario registrar(Usuario datos) {
        validarDatos(datos, true);
        if (repositorio.existsByEmailIgnoreCase(datos.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este correo ya esta registrado");
        }
        if (repositorio.existsByRunIgnoreCase(datos.getRun())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este RUN ya esta registrado");
        }
        datos.setId(siguienteId());
        datos.setRol("Cliente");
        datos.setEmail(datos.getEmail().trim().toLowerCase());
        datos.setPassword(encoder.encode(datos.getPassword()));
        return repositorio.save(datos);
    }

    public Usuario crear(Usuario datos) {
        validarDatos(datos, true);
        if (repositorio.existsByEmailIgnoreCase(datos.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este correo ya esta registrado");
        }
        if (repositorio.existsByRunIgnoreCase(datos.getRun())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este RUN ya esta registrado");
        }
        datos.setId(siguienteId());
        datos.setRol(validarRol(datos.getRol()));
        datos.setEmail(datos.getEmail().trim().toLowerCase());
        datos.setPassword(encoder.encode(datos.getPassword()));
        return repositorio.save(datos);
    }

    public Usuario actualizar(int id, Usuario datos) {
        Usuario actual = buscarPorId(id);
        validarDatos(datos, false);
        repositorio.findByEmailIgnoreCase(datos.getEmail()).ifPresent(otro -> {
            if (otro.getId() != id) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este correo ya esta registrado");
            }
        });
        repositorio.findByRunIgnoreCase(datos.getRun()).ifPresent(otro -> {
            if (otro.getId() != id) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este RUN ya esta registrado");
            }
        });
        actual.setRun(datos.getRun().trim());
        actual.setNombre(datos.getNombre().trim());
        actual.setApellido(datos.getApellido().trim());
        actual.setEmail(datos.getEmail().trim().toLowerCase());
        actual.setRegion(datos.getRegion().trim());
        actual.setComuna(datos.getComuna().trim());
        actual.setDireccion(datos.getDireccion().trim());
        actual.setRol(validarRol(datos.getRol()));
        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            actual.setPassword(encoder.encode(datos.getPassword()));
        }
        return repositorio.save(actual);
    }

    public void eliminar(int id, String emailActual) {
        Usuario usuario = buscarPorId(id);
        if (usuario.getEmail().equalsIgnoreCase(emailActual)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta");
        }
        repositorio.delete(usuario);
    }

    private int siguienteId() {
        return repositorio.findTopByOrderByIdDesc().map(u -> u.getId() + 1).orElse(1);
    }

    private String validarRol(String rol) {
        if (rol == null || !List.of("Administrador", "Vendedor", "Cliente").contains(rol)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol no es valido");
        }
        return rol;
    }

    private void validarDatos(Usuario datos, boolean requierePassword) {
        if (datos.getRun() == null || !validarRun(datos.getRun())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa un RUN valido");
        }
        if (datos.getNombre() == null || datos.getNombre().isBlank()
                || datos.getApellido() == null || datos.getApellido().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre y apellido son obligatorios");
        }
        if (datos.getEmail() == null || !datos.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa un correo valido");
        }
        if (datos.getRegion() == null || datos.getRegion().isBlank()
                || datos.getComuna() == null || datos.getComuna().isBlank()
                || datos.getDireccion() == null || datos.getDireccion().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completa los datos de direccion");
        }
        if (requierePassword && (datos.getPassword() == null || datos.getPassword().length() < 4 || datos.getPassword().length() > 10)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La clave debe tener entre 4 y 10 caracteres");
        }
        if (!requierePassword && datos.getPassword() != null && !datos.getPassword().isBlank()
                && (datos.getPassword().length() < 4 || datos.getPassword().length() > 10)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La clave debe tener entre 4 y 10 caracteres");
        }
    }

    private boolean validarRun(String run) {
        String limpio = run.replace(".", "").replace("-", "").trim().toUpperCase();
        if (!limpio.matches("[0-9]{7,8}[0-9K]")) return false;
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digito = limpio.charAt(limpio.length() - 1);
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
        return esperado == digito;
    }
}
