package com.example.viajesajt.dto.reporte;

import java.math.BigDecimal;

/**
 * Fila del reporte de ventas agrupadas por mes (reservas pagadas).
 */
public record ReporteVentasMensualDTO(
        int anio,
        int mes,
        long totalReservas,
        BigDecimal ingresos,
        long pagosValidados) {
}
