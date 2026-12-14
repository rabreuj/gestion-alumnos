package com.cesur.gestionalumnos;

import java.sql.Connection;
import java.sql.SQLException;
import com.cesur.gestionalumnos.config.DatabaseConfig;

public class TestConexion {
    public static void main(String[] args) {
        try (Connection connection = DatabaseConfig.getConnection()) {
            if (connection.isValid(5)) {
                System.out.println("La conexión fue exitosa!");
            } else {
                System.out.println("La conexión falló.");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
