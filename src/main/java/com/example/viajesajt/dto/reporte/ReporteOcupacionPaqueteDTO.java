package com.example.viajesajt.dto.reporte;

/**
 * Fila del reporte de ocupación por paquete turístico.
 */
public record ReporteOcupacionPaqueteDTO(
        String paquete,
        String ambito,
        int cupoTotal,
        int cuposDisponibles,
        int vendidos,
        double porcentajeOcupacion) {
}
