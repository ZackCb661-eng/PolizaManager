package mx.edu.polizamanager.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conexion {
    private Conexion() { }

    public static Connection abrir() throws SQLException {
        String url = variable("POLIZAS_DB_URL",
                "jdbc:mysql://localhost:3306/gestor_polizas?useSSL=false&serverTimezone=America%2FCancun");
        String usuario = variable("POLIZAS_DB_USER", "root");
        String clave = System.getenv().getOrDefault("POLIZAS_DB_PASSWORD", "");
        return DriverManager.getConnection(url, usuario, clave);
    }

    private static String variable(String nombre, String porDefecto) {
        String valor = System.getenv(nombre);
        return valor == null || valor.isBlank() ? porDefecto : valor;
    }
}
