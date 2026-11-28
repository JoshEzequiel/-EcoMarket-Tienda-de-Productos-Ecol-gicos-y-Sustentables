package cl.duoc.ecomarket.repository;

import cl.duoc.ecomarket.model.Categoria;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RepositorioCategorias extends MongoRepository<Categoria, ObjectId> {
    Optional<Categoria> findByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCase(String nombre);
    Optional<Categoria> findTopByOrderByIdDesc();
}
