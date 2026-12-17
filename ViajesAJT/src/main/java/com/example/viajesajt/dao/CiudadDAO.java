package com.example.viajesajt.dao;

import com.example.viajesajt.entity.Ciudad;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * DAO JDBC con PreparedStatement para el Servlet de demostración de ciudades (Sesiones 4, 6 y 7).
 */
@Repository
@RequiredArgsConstructor
public class CiudadDAO {

    private final Conexion conexion;

    public List<Ciudad> listarTodas() {
        String sql = "SELECT id_ciudad, nombre, pais FROM ciudades ORDER BY nombre ASC";
        List<Ciudad> lista = new ArrayList<>();
        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Ciudad c = new Ciudad();
                c.setIdCiudad(rs.getInt("id_ciudad"));
                c.setNombre(rs.getString("nombre"));
                c.setPais(rs.getString("pais"));
                lista.add(c);
            }
            return lista;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al consultar ciudades en JDBC.", ex);
        }
    }
}
