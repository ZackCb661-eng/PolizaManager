package mx.edu.polizamanager.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class Estilo {
    public static final Color AZUL = new Color(31, 59, 89);
    public static final Color FONDO = new Color(246, 248, 251);
    private Estilo() { }

    public static JPanel formulario(String titulo) {
        JPanel exterior = new JPanel(new BorderLayout(0, 12));
        exterior.setBackground(Color.WHITE);
        exterior.setBorder(new EmptyBorder(18, 18, 18, 18));
        JLabel label = new JLabel(titulo);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        label.setForeground(AZUL);
        exterior.add(label, BorderLayout.NORTH);
        return exterior;
    }

    public static JPanel grilla() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    public static void campo(JPanel p, int fila, String etiqueta, JComponent componente) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila; g.gridx = 0; g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(7, 0, 7, 10);
        JLabel lbl = new JLabel(etiqueta); lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        p.add(lbl, g);
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        componente.setPreferredSize(new Dimension(220, 32));
        p.add(componente, g);
    }

    public static JPanel botones(JButton... botones) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        p.setOpaque(false);
        for (JButton b : botones) {
            b.setFocusPainted(false); b.setPreferredSize(new Dimension(108, 34));
            p.add(b);
        }
        return p;
    }

    public static JPanel tabla(String titulo, JTextField buscar, JScrollPane scroll) {
        JPanel area = new JPanel(new BorderLayout(0, 10));
        area.setBackground(Color.WHITE);
        area.setBorder(new EmptyBorder(18, 18, 18, 18));
        JLabel label = new JLabel(titulo);
        label.setForeground(AZUL);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        JPanel cabecera = new JPanel(new BorderLayout(10, 6));
        cabecera.setOpaque(false);
        cabecera.add(label, BorderLayout.NORTH);
        buscar.setToolTipText("Escriba para filtrar los registros de la tabla");
        buscar.putClientProperty("JTextField.placeholderText", "Buscar...");
        cabecera.add(buscar, BorderLayout.SOUTH);
        area.add(cabecera, BorderLayout.NORTH);
        area.add(scroll, BorderLayout.CENTER);
        return area;
    }

    public static JTable prepararTabla(javax.swing.table.DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(30);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFillsViewportHeight(true);
        return tabla;
    }

    public static void avisar(Component ventana, String mensaje) {
        JOptionPane.showMessageDialog(ventana, mensaje, "PolizaManager", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component ventana, RuntimeException e) {
        JOptionPane.showMessageDialog(ventana, e.getMessage(), "Revise los datos", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component ventana, String entidad) {
        return JOptionPane.showConfirmDialog(ventana,
                "¿Eliminar " + entidad + "? Si tiene registros vinculados, MySQL impedira la operacion.",
                "Confirmar eliminacion", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
