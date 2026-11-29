package com.taskwood.inventario.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Entrega conexiones JDBC. Las credenciales NO estan escritas en el codigo:
 * se leen de db.properties (si existe en el classpath) o de las variables de entorno
 * DB_URL, DB_USER, DB_PASSWORD y (opcional) DB_DRIVER.
 */
public final class ConexionBD {
    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3306/taskwood?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final Properties CONFIG = cargarConfiguracion();

    private ConexionBD() { }

    private static Properties cargarConfiguracion() {
        Properties p = new Properties();
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties", e);
        }
        return p;
    }

    private static String valor(String clavePropiedad, String variableEntorno, String porDefecto) {
        String v = CONFIG.getProperty(clavePropiedad);
        if (v == null || v.isEmpty()) {
            v = System.getenv(variableEntorno);
        }
        return (v == null || v.isEmpty()) ? porDefecto : v;
    }

    public static Connection obtener() throws SQLException {
        // En Tomcat los drivers que van dentro del WAR no se registran solos: hay que cargarlos.
        String driver = valor("db.driver", "DB_DRIVER", "com.mysql.cj.jdbc.Driver");
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontro el driver JDBC: " + driver, e);
        }
        return DriverManager.getConnection(
                valor("db.url", "DB_URL", URL_POR_DEFECTO),
                valor("db.user", "DB_USER", "root"),
                valor("db.password", "DB_PASSWORD", ""));
    }
}
