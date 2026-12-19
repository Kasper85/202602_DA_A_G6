package com.example.viajesajt.dao;

import com.example.viajesajt.entity.Ciudad;
import com.example.viajesajt.entity.Paquete;
import com.example.viajesajt.entity.enums.AmbitoPaquete;
import com.example.viajesajt.entity.enums.EstadoPaquete;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * DAO JDBC con PreparedStatement para el Servlet JSP de paquetes (Sesiones 6, 7 y 10).
 */
@Repository
@RequiredArgsConstructor
public class PaqueteDAO {

    private final Conexion conexion;

    public List<Paquete> listar(Integer idCiudad, String ambito) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_paquete, p.nombre, p.descripcion, p.ambito, p.fecha_salida, p.fecha_retorno, "
                + "p.precio, p.cupo_total, p.cupos_disponibles, p.imagen_url, p.estado, "
                + "c.id_ciudad, c.nombre AS ciudad_nombre, c.pais AS ciudad_pais "
                + "FROM paquetes p "
                + "INNER JOIN ciudades c ON c.id_ciudad = p.id_ciudad_destino "
                + "WHERE p.estado <> 'INACTIVO' "
        );

        List<Object> params = new ArrayList<>();
        if (idCiudad != null && idCiudad > 0) {
            sql.append("AND p.id_ciudad_destino = ? ");
            params.add(idCiudad);
        }
        if (ambito != null && !ambito.isBlank() && !"TODOS".equalsIgnoreCase(ambito)) {
            sql.append("AND p.ambito = ? ");
            params.add(ambito.trim().toUpperCase());
        }
        sql.append("ORDER BY p.fecha_salida ASC");

        List<Paquete> lista = new ArrayList<>();
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer n) {
                    ps.setInt(i + 1, n);
                } else {
                    ps.setString(i + 1, String.valueOf(param));
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ciudad ciudad = new Ciudad();
                    ciudad.setIdCiudad(rs.getInt("id_ciudad"));
                    ciudad.setNombre(rs.getString("ciudad_nombre"));
                    ciudad.setPais(rs.getString("ciudad_pais"));

                    Paquete p = new Paquete();
                    p.setIdPaquete(rs.getInt("id_paquete"));
                    p.setNombre(rs.getString("nombre"));
                    p.setDescripcion(rs.getString("descripcion"));
                    p.setAmbito(AmbitoPaquete.valueOf(rs.getString("ambito")));
                    Date fSalida = rs.getDate("fecha_salida");
                    if (fSalida != null) {
                        p.setFechaSalida(fSalida.toLocalDate());
                    }
                    Date fRetorno = rs.getDate("fecha_retorno");
                    if (fRetorno != null) {
                        p.setFechaRetorno(fRetorno.toLocalDate());
                    }
                    p.setPrecio(rs.getBigDecimal("precio"));
                    p.setCupoTotal(rs.getShort("cupo_total"));
                    p.setCuposDisponibles(rs.getShort("cupos_disponibles"));
                    p.setImagenUrl(rs.getString("imagen_url"));
                    p.setEstado(EstadoPaquete.valueOf(rs.getString("estado")));
                    p.setCiudadDestino(ciudad);
                    lista.add(p);
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al consultar paquetes en JDBC.", ex);
        }
    }
}
