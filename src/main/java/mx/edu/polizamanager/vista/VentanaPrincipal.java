package mx.edu.polizamanager.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class VentanaPrincipal extends JFrame {
    public VentanaPrincipal() {
        super("PolizaManager");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1240, 710);
        setMinimumSize(new Dimension(1080, 630));
        setLocationRelativeTo(null);
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Estilo.FONDO);
        setContentPane(raiz);

        JPanel cabecera = new JPanel(new BorderLayout(8, 6));
        cabecera.setBackground(Estilo.AZUL);
        cabecera.setBorder(new EmptyBorder(19, 24, 19, 24));
        JLabel titulo = new JLabel("POLIZAMANAGER");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel subtitulo = new JLabel("Administracion de clientes, vehiculos y polizas");
        subtitulo.setForeground(new Color(217, 231, 243));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cabecera.add(titulo, BorderLayout.NORTH); cabecera.add(subtitulo, BorderLayout.SOUTH);
        raiz.add(cabecera, BorderLayout.NORTH);

        PanelClientes clientes = new PanelClientes();
        PanelVehiculos vehiculos = new PanelVehiculos();
        PanelPolizas polizas = new PanelPolizas();
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("Clientes", clientes);
        tabs.addTab("Vehiculos", vehiculos);
        tabs.addTab("Polizas", polizas);
        tabs.addChangeListener(e -> {
            try {
                switch (tabs.getSelectedIndex()) {
                    case 0 -> clientes.cargar();
                    case 1 -> vehiculos.cargar();
                    case 2 -> polizas.cargar();
                    default -> { }
                }
            } catch (RuntimeException ex) { Estilo.error(this, ex); }
        });
        raiz.add(tabs, BorderLayout.CENTER);
        JLabel pie = new JLabel("  Seleccione una fila para modificar o eliminar");
        pie.setBorder(new EmptyBorder(10, 22, 10, 22));
        pie.setForeground(new Color(93, 106, 119));
        raiz.add(pie, BorderLayout.SOUTH);
        clientes.cargar();
    }
}
