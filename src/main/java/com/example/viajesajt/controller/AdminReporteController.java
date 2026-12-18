package com.example.viajesajt.controller;

import com.example.viajesajt.dto.reporte.ReporteOcupacionPaqueteDTO;
import com.example.viajesajt.dto.reporte.ReportePagosPendientesDTO;
import com.example.viajesajt.dto.reporte.ReporteReclamacionesSLADTO;
import com.example.viajesajt.dto.reporte.ReporteTabla;
import com.example.viajesajt.dto.reporte.ReporteTopDestinosDTO;
import com.example.viajesajt.dto.reporte.ReporteVentasMensualDTO;
import com.example.viajesajt.service.ReporteExportService;
import com.example.viajesajt.service.ReporteService;
import com.example.viajesajt.util.FormatoUtil;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Reportes administrativos exportables a Excel y PDF.
 * Solo lectura: no modifica ninguna estructura ni dato de la base de datos.
 */
@Controller
@RequestMapping("/admin/reportes")
@RequiredArgsConstructor
public class AdminReporteController {

    private static final String[] MESES = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ReporteService reporteService;
    private final ReporteExportService exportService;
    private final FormatoUtil fmt;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("filasVentas", reporteService.ventasMensuales().size());
        model.addAttribute("filasDestinos", reporteService.topDestinos().size());
        model.addAttribute("filasOcupacion", reporteService.ocupacionPaquetes().size());
        model.addAttribute("filasPagos", reporteService.pagosPendientes().size());
        model.addAttribute("filasReclamaciones", reporteService.reclamacionesSla().size());
        model.addAttribute("nav", "reportes");
        return "admin/reportes";
    }

    @GetMapping("/ventas-mensuales/{formato}")
    public ResponseEntity<byte[]> ventasMensuales(@PathVariable String formato) {
        List<ReporteVentasMensualDTO> datos = reporteService.ventasMensuales();
        List<List<Object>> filas = datos.stream()
                .map(d -> List.<Object>of(
                        String.valueOf(d.anio()),
                        MESES[Math.max(0, Math.min(11, d.mes() - 1))],
                        d.totalReservas(),
                        fmt.moneda(d.ingresos()),
                        d.pagosValidados()))
                .toList();
        ReporteTabla tabla = new ReporteTabla(
                "Ventas Mensuales",
                "Reservas pagadas agrupadas por año y mes",
                List.of("Año", "Mes", "Reservas", "Ingresos", "Pagos validados"),
                filas);
        return exportar(tabla, "ventas_mensuales", formato);
    }

    @GetMapping("/top-destinos/{formato}")
    public ResponseEntity<byte[]> topDestinos(@PathVariable String formato) {
        List<ReporteTopDestinosDTO> datos = reporteService.topDestinos();
        List<List<Object>> filas = datos.stream()
                .map(d -> List.<Object>of(
                        d.destino(),
                        d.pais(),
                        d.reservas(),
                        fmt.moneda(d.ingresos())))
                .toList();
        ReporteTabla tabla = new ReporteTabla(
                "Top Destinos",
                "Destinos con mayor cantidad de reservas pagadas",
                List.of("Destino", "País", "Reservas", "Ingresos"),
                filas);
        return exportar(tabla, "top_destinos", formato);
    }

    @GetMapping("/ocupacion-paquetes/{formato}")
    public ResponseEntity<byte[]> ocupacionPaquetes(@PathVariable String formato) {
        List<ReporteOcupacionPaqueteDTO> datos = reporteService.ocupacionPaquetes();
        List<List<Object>> filas = datos.stream()
                .map(d -> List.<Object>of(
                        d.paquete(),
                        d.ambito(),
                        d.cupoTotal(),
                        d.cuposDisponibles(),
                        d.vendidos(),
                        String.format(Locale.US, "%.1f%%", d.porcentajeOcupacion())))
                .toList();
        ReporteTabla tabla = new ReporteTabla(
                "Ocupación por Paquete",
                "Cupos vendidos y porcentaje de ocupación por paquete turístico",
                List.of("Paquete", "Ámbito", "Cupo total", "Disponibles", "Vendidos", "Ocupación"),
                filas);
        return exportar(tabla, "ocupacion_paquetes", formato);
    }

    @GetMapping("/pagos-pendientes/{formato}")
    public ResponseEntity<byte[]> pagosPendientes(@PathVariable String formato) {
        List<ReportePagosPendientesDTO> datos = reporteService.pagosPendientes();
        List<List<Object>> filas = datos.stream()
                .map(d -> List.<Object>of(
                        d.codigoReserva(),
                        d.cliente(),
                        d.email(),
                        fmt.moneda(d.monto()),
                        d.metodo(),
                        fmt.fechaHora(d.fechaPago()),
                        d.diasPendiente() + " día(s)"))
                .toList();
        ReporteTabla tabla = new ReporteTabla(
                "Pagos Pendientes",
                "Comprobantes de pago a la espera de validación",
                List.of("Reserva", "Cliente", "Correo", "Monto", "Método", "Fecha de pago", "Antigüedad"),
                filas);
        return exportar(tabla, "pagos_pendientes", formato);
    }

    @GetMapping("/reclamaciones-sla/{formato}")
    public ResponseEntity<byte[]> reclamacionesSla(@PathVariable String formato) {
        List<ReporteReclamacionesSLADTO> datos = reporteService.reclamacionesSla();
        List<List<Object>> filas = datos.stream()
                .map(d -> List.<Object>of(
                        d.codigo(),
                        d.tipo(),
                        d.estado(),
                        fmt.fechaHora(d.fechaCreacion()),
                        fmt.fechaHora(d.fechaRespuesta()),
                        d.diasResolucion() + " día(s)"))
                .toList();
        ReporteTabla tabla = new ReporteTabla(
                "Reclamaciones - SLA",
                "Tiempo de atención de las reclamaciones registradas",
                List.of("Código", "Tipo", "Estado", "Registrada", "Respondida", "Días de atención"),
                filas);
        return exportar(tabla, "reclamaciones_sla", formato);
    }

    private ResponseEntity<byte[]> exportar(ReporteTabla tabla, String nombreBase, String formato) {
        String fecha = LocalDate.now().toString();
        if ("pdf".equalsIgnoreCase(formato)) {
            byte[] contenido = exportService.exportarPdf(tabla);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=" + nombreBase + "_" + fecha + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(contenido);
        }
        byte[] contenido = exportService.exportarExcel(tabla);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=" + nombreBase + "_" + fecha + ".xlsx")
                .contentType(XLSX)
                .body(contenido);
    }
}
