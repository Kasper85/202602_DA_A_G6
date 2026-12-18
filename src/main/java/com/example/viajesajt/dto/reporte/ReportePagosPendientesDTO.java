package com.example.viajesajt.dto.reporte;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Fila del reporte de pagos pendientes de validación.
 */
public record ReportePagosPendientesDTO(
        String codigoReserva,
        String cliente,
        String email,
        BigDecimal monto,
        String metodo,
        LocalDateTime fechaPago,
        int diasPendiente) {
}
