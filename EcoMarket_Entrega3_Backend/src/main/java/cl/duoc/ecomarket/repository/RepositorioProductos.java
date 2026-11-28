package cl.duoc.ecomarket.repository;

import cl.duoc.ecomarket.model.Producto;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RepositorioProductos extends MongoRepository<Producto, ObjectId> {
    Optional<Producto> findProductoById(int id);
    Optional<Producto> findByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, int id);
    Optional<Producto> findTopByOrderByIdDesc();
}
