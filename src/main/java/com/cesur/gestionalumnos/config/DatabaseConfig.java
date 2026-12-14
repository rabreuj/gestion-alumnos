package com.cesur.gestionalumnos.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    public static final String URL = "jdbc:postgresql://localhost:5432/gestion_alumnos";
    public static final String USER = "dam";
    public static final String PASSWORD = "dam123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
