package mx.edu.polizamanager.vista;

import mx.edu.polizamanager.dao.ClienteDAO;
import mx.edu.polizamanager.modelo.Cliente;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

public class PanelClientes extends JPanel {
    private final ClienteDAO dao = new ClienteDAO();
    private final JTextField nombre = new JTextField(), telefono = new JTextField(), correo = new JTextField();
    private final JTextField buscar = new JTextField();
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"ID", "Nombre", "Telefono", "Correo"}, 0) {
        @Override public boolean isCellEditable(int fila, int col) { return false; }
    };
    private final JTable tabla = Estilo.prepararTabla(modelo);
    private int idEditar = 0;

    public PanelClientes() {
        super(new BorderLayout(15, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JPanel form = Estilo.formulario("Datos del cliente");
        JPanel campos = Estilo.grilla();
        Estilo.campo(campos, 0, "Nombre *", nombre);
        Estilo.campo(campos, 1, "Telefono", telefono);
        Estilo.campo(campos, 2, "Correo", correo);
        form.add(campos, BorderLayout.CENTER);
        JButton guardar = new JButton("Guardar");
        JButton nuevo = new JButton("Nuevo");
        JButton eliminar = new JButton("Eliminar");
        form.add(Estilo.botones(guardar, nuevo, eliminar), BorderLayout.SOUTH);
        guardar.addActionListener(e -> guardar());
        nuevo.addActionListener(e -> limpiar());
        eliminar.addActionListener(e -> eliminar());
        JPanel resultados = Estilo.tabla("Clientes registrados", buscar, new JScrollPane(tabla));
        JSplitPane dividido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, form, resultados);
        dividido.setResizeWeight(0.38); dividido.setBorder(null); dividido.setDividerSize(8);
        add(dividido, BorderLayout.CENTER);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) seleccionar();
        });
        buscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
    }

    public void cargar() {
        modelo.setRowCount(0);
        for (Cliente c : dao.listar()) modelo.addRow(new Object[]{c.id(), c.nombre(), c.telefono(), c.correo()});
    }

    private void seleccionar() {
        int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
        idEditar = (int) modelo.getValueAt(fila, 0);
        nombre.setText((String) modelo.getValueAt(fila, 1));
        telefono.setText((String) modelo.getValueAt(fila, 2));
        correo.setText((String) modelo.getValueAt(fila, 3));
    }

    private void guardar() {
        try {
            dao.guardar(new Cliente(idEditar, nombre.getText(), telefono.getText(), correo.getText()));
            cargar(); limpiar(); Estilo.avisar(this, "Cliente guardado correctamente.");
        } catch (RuntimeException ex) { Estilo.error(this, ex); }
    }

    private void eliminar() {
        if (idEditar == 0) { Estilo.avisar(this, "Seleccione un cliente de la tabla."); return; }
        if (!Estilo.confirmar(this, "este cliente")) return;
        try { dao.eliminar(idEditar); cargar(); limpiar(); Estilo.avisar(this, "Cliente eliminado."); }
        catch (RuntimeException ex) { Estilo.error(this, ex); }
    }

    private void limpiar() {
        idEditar = 0; tabla.clearSelection(); nombre.setText(""); telefono.setText(""); correo.setText("");
    }

    private void filtrar() {
        @SuppressWarnings("unchecked") TableRowSorter<DefaultTableModel> sorter =
                (TableRowSorter<DefaultTableModel>) tabla.getRowSorter();
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(buscar.getText().trim())));
    }
}
