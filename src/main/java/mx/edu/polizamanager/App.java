package mx.edu.polizamanager;

import mx.edu.polizamanager.config.Conexion;
import mx.edu.polizamanager.vista.VentanaPrincipal;
import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

public final class App {
    private App() { }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        try (Connection cn = Conexion.abrir()) {
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar con MySQL.\n\n" +
                    "1. Ejecute sql/schema.sql en su servidor MySQL o MariaDB.\n" +
                    "2. Revise el usuario y la contrasena de la conexion.\n" +
                    "3. Compruebe que el servidor de base de datos este iniciado.\n\n" + e.getMessage(),
                    "Conexion no disponible", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
