package com.example.viajesajt.service;

import com.example.viajesajt.dao.ReporteDAO;
import com.example.viajesajt.dto.reporte.ReporteOcupacionPaqueteDTO;
import com.example.viajesajt.dto.reporte.ReportePagosPendientesDTO;
import com.example.viajesajt.dto.reporte.ReporteReclamacionesSLADTO;
import com.example.viajesajt.dto.reporte.ReporteTopDestinosDTO;
import com.example.viajesajt.dto.reporte.ReporteVentasMensualDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Acceso a los datos de reportes administrativos (solo lectura).
 */
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ReporteDAO reporteDAO;

    public List<ReporteVentasMensualDTO> ventasMensuales() {
        return reporteDAO.ventasMensuales();
    }

    public List<ReporteTopDestinosDTO> topDestinos() {
        return reporteDAO.topDestinos();
    }

    public List<ReporteOcupacionPaqueteDTO> ocupacionPaquetes() {
        return reporteDAO.ocupacionPaquetes();
    }

    public List<ReportePagosPendientesDTO> pagosPendientes() {
        return reporteDAO.pagosPendientes();
    }

    public List<ReporteReclamacionesSLADTO> reclamacionesSla() {
        return reporteDAO.reclamacionesSla();
    }
}
