package com.example.viajesajt.dto.email;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * Datos desacoplados de la entidad Reserva para construir correos electrónicos
 * dentro de la transacción y enviarlos de forma asíncrona sin riesgo de LazyInitializationException.
 */
@Getter
@Setter
public class EmailReservaDTO {

    private String codigo;
    private String clienteNombre;
    private BigDecimal montoTotal;
    private LocalDateTime fechaExpiracion;
    private String observaciones;
    private List<ItemPaquete> paquetes = new ArrayList<>();

    @Getter
    @Setter
    public static class ItemPaquete {
        private String nombre;
        private String ciudad;
        private LocalDate fechaSalida;
        private LocalDate fechaRetorno;
        private int pasajeros;
    }
}
