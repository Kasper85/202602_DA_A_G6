package com.example.viajesajt.dao;

import com.example.viajesajt.dto.DashboardKpiDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * DAO JDBC puro con PreparedStatement para KPIs y reservas recientes del Dashboard (Sesiones 4 y 6).
 */
@Repository
@RequiredArgsConstructor
public class DashboardDAO {

    private final Conexion conexion;

    public DashboardKpiDTO obtenerResumen() {
        DashboardKpiDTO kpi = new DashboardKpiDTO();
        String sqlKpis = "SELECT "
                + "(SELECT COUNT(*) FROM reservas) AS total_reservas, "
                + "(SELECT COUNT(*) FROM reservas WHERE estado = 'PENDIENTE') AS reservas_pendientes, "
                + "(SELECT COUNT(*) FROM reservas WHERE estado = 'PAGADA') AS reservas_pagadas, "
                + "(SELECT COUNT(*) FROM pagos WHERE estado = 'PENDIENTE') AS pagos_pendientes, "
                + "(SELECT COALESCE(SUM(monto), 0) FROM pagos WHERE estado = 'VALIDADO') AS ventas_validadas, "
                + "(SELECT COUNT(*) FROM paquetes WHERE estado = 'DISPONIBLE') AS paquetes_activos, "
                + "(SELECT COUNT(*) FROM reclamaciones WHERE estado IN ('NUEVO', 'EN_PROCESO')) AS reclamaciones_pendientes";

        String sqlRecientes = "SELECT TOP 8 r.codigo, CONCAT(p.nombres, ' ', p.apellidos) AS cliente_nombre, "
                + "r.monto_total, r.estado, r.fecha_reserva "
                + "FROM reservas r "
                + "JOIN usuarios u ON r.id_usuario = u.id_usuario "
                + "JOIN personas p ON u.id_persona = p.id_persona "
                + "ORDER BY r.fecha_reserva DESC";

        try (Connection con = conexion.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sqlKpis);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kpi.setTotalReservas(rs.getInt("total_reservas"));
                    kpi.setReservasPendientes(rs.getInt("reservas_pendientes"));
                    kpi.setReservasPagadas(rs.getInt("reservas_pagadas"));
                    kpi.setPagosPendientes(rs.getInt("pagos_pendientes"));
                    BigDecimal ventas = rs.getBigDecimal("ventas_validadas");
                    kpi.setVentasValidadas(ventas != null ? ventas : BigDecimal.ZERO);
                    kpi.setPaquetesActivos(rs.getInt("paquetes_activos"));
                    kpi.setReclamacionesPendientes(rs.getInt("reclamaciones_pendientes"));
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlRecientes);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DashboardKpiDTO.ReservaRecienteDTO item = new DashboardKpiDTO.ReservaRecienteDTO();
                    item.setCodigo(rs.getString("codigo"));
                    item.setClienteNombre(rs.getString("cliente_nombre"));
                    item.setMontoTotal(rs.getBigDecimal("monto_total"));
                    item.setEstado(rs.getString("estado"));
                    Timestamp ts = rs.getTimestamp("fecha_reserva");
                    item.setFechaReserva(ts != null ? ts.toLocalDateTime() : null);
                    kpi.getReservasRecientes().add(item);
                }
            }
            return kpi;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al consultar KPIs del dashboard.", ex);
        }
    }
}
