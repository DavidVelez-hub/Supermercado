package com.example.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // Configuracion de la base de datos
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
    private static final String DB_NAME = "supermercadoIU";
    private static final String URL = "jdbc:mysql://localhost:3306/" + DB_NAME + "?useSSL=false&serverTimezone=UTC";
    private static final String USER = "adminIU";
    private static final String PASSWORD = "passwordIU123";

    // Inicializar la base de datos
     
    public static void inicializarBaseDeDatos() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            }
        } catch (Exception e) {
            System.err.println(" Advertencia: No se pudo verificar/crear la base de datos automaticamente.");
            System.err.println(" Detalle del error: " + e.getMessage());
            System.err.println(" Asegurese de que MySQL este corriendo y las credenciales sean correctas.");
        }
    }

    /**
     * obtener la coneccion a la base de datos
     * @return Connection objeto de conexion JDBC
     * @throws SQLException si hay errores de red o credenciales
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println(" Error: No se encontro el driver de MySQL.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
