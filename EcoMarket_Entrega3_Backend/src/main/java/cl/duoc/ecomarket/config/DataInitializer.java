package cl.duoc.ecomarket.config;

import cl.duoc.ecomarket.model.Categoria;
import cl.duoc.ecomarket.model.Producto;
import cl.duoc.ecomarket.model.Usuario;
import cl.duoc.ecomarket.repository.RepositorioCategorias;
import cl.duoc.ecomarket.repository.RepositorioProductos;
import cl.duoc.ecomarket.repository.RepositorioUsuarios;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RepositorioProductos productos;
    private final RepositorioCategorias categorias;
    private final RepositorioUsuarios usuarios;
    private final ObjectMapper mapper;
    private final PasswordEncoder encoder;

    @Value("${app.seed-data:true}")
    private boolean cargarDatos;

    public DataInitializer(RepositorioProductos productos, RepositorioCategorias categorias,
                           RepositorioUsuarios usuarios, ObjectMapper mapper, PasswordEncoder encoder) {
        this.productos = productos;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.mapper = mapper;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!cargarDatos) return;

        if (categorias.count() == 0) {
            List<String> nombres = List.of("Hogar Sustentable", "Cuidado Personal", "Alimentos Organicos",
                    "Moda Reciclada", "Tecnologia Eco");
            for (int i = 0; i < nombres.size(); i++) {
                categorias.save(new Categoria(i + 1, nombres.get(i)));
            }
        }

        if (productos.count() == 0) {
            ClassPathResource recurso = new ClassPathResource("data/productos.json");
            try (InputStream entrada = recurso.getInputStream()) {
                List<Producto> lista = mapper.readValue(entrada, new TypeReference<List<Producto>>() {});
                for (Producto producto : lista) {
                    categorias.findByNombreIgnoreCase(producto.getCategoria())
                            .ifPresent(categoria -> producto.setCategoriaId(categoria.getId()));
                }
                productos.saveAll(lista);
            }
        }

        crearUsuarioInicial("11111111-1", "Administrador", "EcoMarket", "admin@ecomarket.cl",
                "Admin123", "Administrador");
        crearUsuarioInicial("22222222-2", "Vendedor", "EcoMarket", "ventas@ecomarket.cl",
                "Ventas123", "Vendedor");
    }

    private void crearUsuarioInicial(String run, String nombre, String apellido, String email,
                                     String password, String rol) {
        if (usuarios.existsByEmailIgnoreCase(email)) return;
        int id = usuarios.findTopByOrderByIdDesc().map(u -> u.getId() + 1).orElse(1);
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setRun(run);
        usuario.setNombre(nombre);
        usuario.setApellido(apellido);
        usuario.setEmail(email);
        usuario.setPassword(encoder.encode(password));
        usuario.setRol(rol);
        usuario.setRegion("Metropolitana");
        usuario.setComuna("Santiago");
        usuario.setDireccion("Tienda EcoMarket");
        usuarios.save(usuario);
    }
}
