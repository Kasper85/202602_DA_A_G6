package com.example.viajesajt.dto.email;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * Datos desacoplados de la entidad Pago para notificaciones de pago validado/rechazado.
 */
@Getter
@Setter
public class EmailPagoDTO {

    private String codigoReserva;
    private String clienteNombre;
    private String metodo;
    private BigDecimal monto;
    private String numeroOperacion;
    private String motivoRechazo;
    private LocalDateTime fechaVerificacion;
}
