package com.example.viajesajt.dao;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Proveedor de conexiones JDBC respaldado por el DataSource de Spring (Sesiones 4 y 6).
 */
@Component
@RequiredArgsConstructor
public class Conexion {

    private final DataSource dataSource;

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
