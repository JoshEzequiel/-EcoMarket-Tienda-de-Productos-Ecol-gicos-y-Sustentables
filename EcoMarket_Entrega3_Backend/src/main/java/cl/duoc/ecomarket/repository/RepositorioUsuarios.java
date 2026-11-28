package cl.duoc.ecomarket.repository;

import cl.duoc.ecomarket.model.Usuario;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RepositorioUsuarios extends MongoRepository<Usuario, ObjectId> {
    Optional<Usuario> findUsuarioById(int id);
    Optional<Usuario> findByEmailIgnoreCase(String email);
    Optional<Usuario> findByRunIgnoreCase(String run);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByRunIgnoreCase(String run);
    Optional<Usuario> findTopByOrderByIdDesc();
}
