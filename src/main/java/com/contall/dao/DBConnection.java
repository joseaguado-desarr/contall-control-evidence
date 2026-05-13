package com.contall.dao;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase utilitaria para gestionar la conexión JDBC a MySQL.
 * Lee la configuración desde el archivo db.properties.
 */
public class DBConnection {

    private static String URL;
    private static String USERNAME;
    private static String PASSWORD;
    private static String DRIVER;

    // Bloque estático para cargar configuración al inicializar la clase
    static {
        try {
            Properties props = new Properties();
            InputStream input = DBConnection.class.getClassLoader()
                    .getResourceAsStream("db.properties");

            if (input != null) {
                props.load(input);
                DRIVER = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
                URL = props.getProperty("db.url", "jdbc:mysql://localhost:3306/contall_db");
                USERNAME = props.getProperty("db.username", "root");
                PASSWORD = props.getProperty("db.password", "");
                input.close();
            } else {
                // Valores por defecto si no se encuentra el archivo
                DRIVER = "com.mysql.cj.jdbc.Driver";
                URL = "jdbc:mysql://localhost:3306/contall_db?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true";
                USERNAME = "root";
                PASSWORD = "";
            }

            // Registrar el driver JDBC
            Class.forName(DRIVER);
            System.out.println("[ContALL] Driver MySQL cargado correctamente.");

        } catch (Exception e) {
            System.err.println("[ContALL] Error al cargar configuración de BD: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Obtiene una conexión activa a la base de datos MySQL.
     * @return Connection objeto de conexión JDBC
     * @throws SQLException si no se puede establecer la conexión
     */
    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            return conn;
        } catch (SQLException e) {
            System.err.println("[ContALL] Error al conectar con la base de datos: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Cierra la conexión de forma segura.
     * @param conn conexión a cerrar
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("[ContALL] Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Prueba la conexión a la base de datos.
     * @return true si la conexión es exitosa
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
