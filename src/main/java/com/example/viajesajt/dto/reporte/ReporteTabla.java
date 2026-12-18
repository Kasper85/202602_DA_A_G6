package com.example.viajesajt.dto.reporte;

import java.util.List;

/**
 * Estructura genérica de un reporte tabular listo para exportarse a Excel o PDF.
 */
public record ReporteTabla(
        String titulo,
        String subtitulo,
        List<String> columnas,
        List<List<Object>> filas) {
}
