package com.example.viajesajt.dao;

import com.example.viajesajt.dto.reporte.ReporteOcupacionPaqueteDTO;
import com.example.viajesajt.dto.reporte.ReportePagosPendientesDTO;
import com.example.viajesajt.dto.reporte.ReporteReclamacionesSLADTO;
import com.example.viajesajt.dto.reporte.ReporteTopDestinosDTO;
import com.example.viajesajt.dto.reporte.ReporteVentasMensualDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * DAO JDBC (PreparedStatement) para los reportes exportables del panel administrativo.
 * Solo ejecuta consultas de lectura: no crea ni modifica estructuras de la base de datos.
 */
@Repository
@RequiredArgsConstructor
public class ReporteDAO {

    private final Conexion conexion;

    public List<ReporteVentasMensualDTO> ventasMensuales() {
        String sql = "SELECT YEAR(r.fecha_reserva) AS anio, MONTH(r.fecha_reserva) AS mes, "
                   + "COUNT(*) AS total_reservas, COALESCE(SUM(r.monto_total), 0) AS ingresos, "
                   + "COALESCE(SUM(pv.pagos_validados), 0) AS pagos_validados "
                   + "FROM reservas r "
                   + "LEFT JOIN (SELECT id_reserva, COUNT(*) AS pagos_validados FROM pagos "
                   + "WHERE estado = 'VALIDADO' GROUP BY id_reserva) pv ON pv.id_reserva = r.id_reserva "
                   + "WHERE r.estado = 'PAGADA' "
                   + "GROUP BY YEAR(r.fecha_reserva), MONTH(r.fecha_reserva) "
                   + "ORDER BY anio DESC, mes DESC";
        List<ReporteVentasMensualDTO> lista = new ArrayList<>();
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ReporteVentasMensualDTO(
                        rs.getInt("anio"),
                        rs.getInt("mes"),
                        rs.getLong("total_reservas"),
                        valorMoneda(rs.getBigDecimal("ingresos")),
                        rs.getLong("pagos_validados")));
            }
            return lista;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al generar el reporte de ventas mensuales.", ex);
        }
    }

    public List<ReporteTopDestinosDTO> topDestinos() {
        String sql = "SELECT c.nombre AS destino, c.pais, "
                   + "COUNT(DISTINCT r.id_reserva) AS reservas, "
                   + "COALESCE(SUM(rd.subtotal), 0) AS ingresos "
                   + "FROM reservas r "
                   + "JOIN reserva_detalle rd ON rd.id_reserva = r.id_reserva "
                   + "JOIN paquetes p ON p.id_paquete = rd.id_paquete "
                   + "JOIN ciudades c ON c.id_ciudad = p.id_ciudad_destino "
                   + "WHERE r.estado = 'PAGADA' "
                   + "GROUP BY c.id_ciudad, c.nombre, c.pais "
                   + "ORDER BY reservas DESC, ingresos DESC";
        List<ReporteTopDestinosDTO> lista = new ArrayList<>();
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ReporteTopDestinosDTO(
                        rs.getString("destino"),
                        rs.getString("pais"),
                        rs.getLong("reservas"),
                        valorMoneda(rs.getBigDecimal("ingresos"))));
            }
            return lista;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al generar el reporte de destinos más vendidos.", ex);
        }
    }

    public List<ReporteOcupacionPaqueteDTO> ocupacionPaquetes() {
        String sql = "SELECT p.nombre AS paquete, p.ambito, p.cupo_total, p.cupos_disponibles, "
                   + "(p.cupo_total - p.cupos_disponibles) AS vendidos, "
                   + "CASE WHEN p.cupo_total > 0 "
                   + "THEN CAST(p.cupo_total - p.cupos_disponibles AS FLOAT) / p.cupo_total * 100 "
                   + "ELSE 0 END AS pct_ocupacion "
                   + "FROM paquetes p "
                   + "ORDER BY pct_ocupacion DESC, p.nombre ASC";
        List<ReporteOcupacionPaqueteDTO> lista = new ArrayList<>();
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ReporteOcupacionPaqueteDTO(
                        rs.getString("paquete"),
                        rs.getString("ambito"),
                        rs.getInt("cupo_total"),
                        rs.getInt("cupos_disponibles"),
                        rs.getInt("vendidos"),
                        rs.getDouble("pct_ocupacion")));
            }
            return lista;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al generar el reporte de ocupación de paquetes.", ex);
        }
    }

    public List<ReportePagosPendientesDTO> pagosPendientes() {
        String sql = "SELECT r.codigo AS codigo_reserva, "
                   + "CONCAT(per.nombres, ' ', per.apellidos) AS cliente, u.email AS email, "
                   + "pg.monto, pg.metodo, pg.fecha_pago, "
                   + "DATEDIFF(DAY, pg.fecha_pago, SYSDATETIME()) AS dias_pendiente "
                   + "FROM pagos pg "
                   + "JOIN reservas r ON pg.id_reserva = r.id_reserva "
                   + "JOIN usuarios u ON r.id_usuario = u.id_usuario "
                   + "JOIN personas per ON u.id_persona = per.id_persona "
                   + "WHERE pg.estado = 'PENDIENTE' "
                   + "ORDER BY dias_pendiente DESC, pg.fecha_pago ASC";
        List<ReportePagosPendientesDTO> lista = new ArrayList<>();
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp fecha = rs.getTimestamp("fecha_pago");
                lista.add(new ReportePagosPendientesDTO(
                        rs.getString("codigo_reserva"),
                        rs.getString("cliente"),
                        rs.getString("email"),
                        valorMoneda(rs.getBigDecimal("monto")),
                        rs.getString("metodo"),
                        fecha != null ? fecha.toLocalDateTime() : null,
                        rs.getInt("dias_pendiente")));
            }
            return lista;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al generar el reporte de pagos pendientes.", ex);
        }
    }

    public List<ReporteReclamacionesSLADTO> reclamacionesSla() {
        String sql = "SELECT rec.codigo, rec.tipo, rec.estado, rec.created_at AS fecha_creacion, "
                   + "rec.fecha_respuesta, "
                   + "DATEDIFF(DAY, rec.created_at, COALESCE(rec.fecha_respuesta, SYSDATETIME())) AS dias_resolucion "
                   + "FROM reclamaciones rec "
                   + "ORDER BY dias_resolucion DESC, rec.created_at ASC";
        List<ReporteReclamacionesSLADTO> lista = new ArrayList<>();
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp creacion = rs.getTimestamp("fecha_creacion");
                Timestamp respuesta = rs.getTimestamp("fecha_respuesta");
                lista.add(new ReporteReclamacionesSLADTO(
                        rs.getString("codigo"),
                        rs.getString("tipo"),
                        rs.getString("estado"),
                        creacion != null ? creacion.toLocalDateTime() : null,
                        respuesta != null ? respuesta.toLocalDateTime() : null,
                        rs.getInt("dias_resolucion")));
            }
            return lista;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al generar el reporte de reclamaciones (SLA).", ex);
        }
    }

    private BigDecimal valorMoneda(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
