package com.example.viajesajt.dto.reporte;

import java.math.BigDecimal;

/**
 * Fila del reporte de destinos más vendidos.
 */
public record ReporteTopDestinosDTO(
        String destino,
        String pais,
        long reservas,
        BigDecimal ingresos) {
}
