package cl.duoc.ecomarket.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class BoletaRequest {
    private DatosCliente cliente;
    private List<ItemRequest> items;
    private String cupon;
    private boolean aprobado;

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
    public static class ItemRequest {
        private int id;
        private int cantidad;
    }
}
