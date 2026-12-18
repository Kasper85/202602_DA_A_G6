package com.example.viajesajt.dto.reporte;

import java.time.LocalDateTime;

/**
 * Fila del reporte de reclamaciones con su tiempo de atención (SLA).
 */
public record ReporteReclamacionesSLADTO(
        String codigo,
        String tipo,
        String estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaRespuesta,
        int diasResolucion) {
}
