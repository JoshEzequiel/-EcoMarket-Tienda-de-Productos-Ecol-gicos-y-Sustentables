package cl.duoc.ecomarket.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "boletas")
public class Boleta {
    @Id
    @JsonIgnore
    private ObjectId mongoId;

    private int id;
    private int usuarioId;
    private String usuarioEmail;
    private Instant fecha;
    private DatosCliente cliente;
    private List<DetalleBoleta> items;
    private int subtotal;
    private int descuento;
    private int total;
    private String estado;
    private String cupon;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class DatosCliente {
        private String nombre;
        private String apellido;
        private String email;
        private String direccion;
        private String region;
        private String comuna;
        private String instrucciones;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class DetalleBoleta {
        private int id;
        private String nombre;
        private String imagen;
        private int precio;
        private int cantidad;
    }
}
