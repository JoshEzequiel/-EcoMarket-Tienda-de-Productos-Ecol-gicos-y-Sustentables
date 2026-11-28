package cl.duoc.ecomarket.repository;

import cl.duoc.ecomarket.model.Boleta;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RepositorioBoletas extends MongoRepository<Boleta, ObjectId> {
    Optional<Boleta> findBoletaById(int id);
    Optional<Boleta> findTopByOrderByIdDesc();
}
