package com.example.viajesajt.dao;

import com.example.viajesajt.dto.ReclamacionDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * DAO JDBC puro con PreparedStatement para el módulo de Reclamaciones (Sesiones 4 y 6).
 */
@Repository
@RequiredArgsConstructor
public class ReclamacionDAO {

    private final Conexion conexion;

    public int insertar(ReclamacionDTO dto) {
        String sql = "INSERT INTO reclamaciones (id_usuario, id_reserva, codigo, tipo, descripcion, pedido, estado) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, dto.getIdUsuario());
            if (dto.getIdReserva() != null) {
                ps.setInt(2, dto.getIdReserva());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, dto.getCodigo());
            ps.setString(4, dto.getTipo());
            ps.setString(5, dto.getDescripcion());
            if (dto.getPedido() != null && !dto.getPedido().isBlank()) {
                ps.setString(6, dto.getPedido());
            } else {
                ps.setNull(6, Types.NVARCHAR);
            }
            ps.setString(7, dto.getEstado());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        dto.setIdReclamacion(rs.getInt(1));
                    }
                }
            }
            return filas;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al registrar la reclamación en JDBC.", ex);
        }
    }

    public boolean existeCodigo(String codigo) {
        String sql = "SELECT 1 FROM reclamaciones WHERE codigo = ?";
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al verificar código de reclamación.", ex);
        }
    }

    public List<ReclamacionDTO> listarPorUsuario(int idUsuario) {
        String sql = "SELECT r.*, res.codigo AS reserva_codigo, "
                   + "CONCAT(per.nombres, ' ', per.apellidos) AS usuario_nombre, u.email AS usuario_email, "
                   + "CONCAT(perr.nombres, ' ', perr.apellidos) AS usuario_responde_nombre "
                   + "FROM reclamaciones r "
                   + "JOIN usuarios u ON r.id_usuario = u.id_usuario "
                   + "JOIN personas per ON u.id_persona = per.id_persona "
                   + "LEFT JOIN reservas res ON r.id_reserva = res.id_reserva "
                   + "LEFT JOIN usuarios ur ON r.id_usuario_responde = ur.id_usuario "
                   + "LEFT JOIN personas perr ON ur.id_persona = perr.id_persona "
                   + "WHERE r.id_usuario = ? "
                   + "ORDER BY r.created_at DESC";
        List<ReclamacionDTO> lista = new ArrayList<>();
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al listar reclamaciones del usuario.", ex);
        }
    }

    public List<ReclamacionDTO> listarAdmin(String estado) {
        String sql = "SELECT r.*, res.codigo AS reserva_codigo, "
                   + "CONCAT(per.nombres, ' ', per.apellidos) AS usuario_nombre, u.email AS usuario_email, "
                   + "CONCAT(perr.nombres, ' ', perr.apellidos) AS usuario_responde_nombre "
                   + "FROM reclamaciones r "
                   + "JOIN usuarios u ON r.id_usuario = u.id_usuario "
                   + "JOIN personas per ON u.id_persona = per.id_persona "
                   + "LEFT JOIN reservas res ON r.id_reserva = res.id_reserva "
                   + "LEFT JOIN usuarios ur ON r.id_usuario_responde = ur.id_usuario "
                   + "LEFT JOIN personas perr ON ur.id_persona = perr.id_persona "
                   + "WHERE (? IS NULL OR r.estado = ?) "
                   + "ORDER BY CASE WHEN r.estado = 'NUEVO' THEN 0 WHEN r.estado = 'EN_PROCESO' THEN 1 ELSE 2 END, r.created_at DESC";
        List<ReclamacionDTO> lista = new ArrayList<>();
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (estado != null && !estado.isBlank()) {
                ps.setString(1, estado);
                ps.setString(2, estado);
            } else {
                ps.setNull(1, Types.NVARCHAR);
                ps.setNull(2, Types.NVARCHAR);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al listar reclamaciones para administración.", ex);
        }
    }

    public ReclamacionDTO buscarPorId(int idReclamacion) {
        String sql = "SELECT r.*, res.codigo AS reserva_codigo, "
                   + "CONCAT(per.nombres, ' ', per.apellidos) AS usuario_nombre, u.email AS usuario_email, "
                   + "CONCAT(perr.nombres, ' ', perr.apellidos) AS usuario_responde_nombre "
                   + "FROM reclamaciones r "
                   + "JOIN usuarios u ON r.id_usuario = u.id_usuario "
                   + "JOIN personas per ON u.id_persona = per.id_persona "
                   + "LEFT JOIN reservas res ON r.id_reserva = res.id_reserva "
                   + "LEFT JOIN usuarios ur ON r.id_usuario_responde = ur.id_usuario "
                   + "LEFT JOIN personas perr ON ur.id_persona = perr.id_persona "
                   + "WHERE r.id_reclamacion = ?";
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idReclamacion);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al consultar la reclamación.", ex);
        }
    }

    public int actualizarRespuesta(int idReclamacion, String estado, String respuesta, int idUsuarioResponde) {
        String sql = "UPDATE reclamaciones SET estado = ?, respuesta = ?, id_usuario_responde = ?, fecha_respuesta = SYSDATETIME() "
                   + "WHERE id_reclamacion = ?";
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            if (respuesta != null && !respuesta.isBlank()) {
                ps.setString(2, respuesta.trim());
            } else {
                ps.setNull(2, Types.NVARCHAR);
            }
            ps.setInt(3, idUsuarioResponde);
            ps.setInt(4, idReclamacion);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al responder la reclamación.", ex);
        }
    }

    private ReclamacionDTO mapear(ResultSet rs) throws SQLException {
        ReclamacionDTO dto = new ReclamacionDTO();
        dto.setIdReclamacion(rs.getInt("id_reclamacion"));
        dto.setIdUsuario(rs.getInt("id_usuario"));
        dto.setUsuarioNombre(rs.getString("usuario_nombre"));
        dto.setUsuarioEmail(rs.getString("usuario_email"));
        int idRes = rs.getInt("id_reserva");
        dto.setIdReserva(rs.wasNull() ? null : idRes);
        dto.setReservaCodigo(rs.getString("reserva_codigo"));
        dto.setCodigo(rs.getString("codigo"));
        dto.setTipo(rs.getString("tipo"));
        dto.setDescripcion(rs.getString("descripcion"));
        dto.setPedido(rs.getString("pedido"));
        dto.setEstado(rs.getString("estado"));
        dto.setRespuesta(rs.getString("respuesta"));
        int idResp = rs.getInt("id_usuario_responde");
        dto.setIdUsuarioResponde(rs.wasNull() ? null : idResp);
        dto.setUsuarioRespondeNombre(rs.getString("usuario_responde_nombre"));
        Timestamp fResp = rs.getTimestamp("fecha_respuesta");
        dto.setFechaRespuesta(fResp != null ? fResp.toLocalDateTime() : null);
        Timestamp fCre = rs.getTimestamp("created_at");
        dto.setCreatedAt(fCre != null ? fCre.toLocalDateTime() : null);
        return dto;
    }
}
