package cl.duoc.ecomarket.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "productos")
public class Producto {
    @Id
    @JsonIgnore
    private ObjectId mongoId;

    @Field("id")
    @Schema(description = "Identificador numerico del producto", example = "1")
    private int id;

    private String codigo;
    private String nombre;
    private String descripcion;
    private int precio;
    private int stock;
    private int stockCritico;
    private String categoria;
    private int categoriaId;
    private String imagen;
    private boolean oferta;
    private int descuento;
}
