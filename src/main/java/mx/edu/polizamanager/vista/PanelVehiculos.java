package mx.edu.polizamanager.vista;

import mx.edu.polizamanager.dao.ClienteDAO;
import mx.edu.polizamanager.dao.VehiculoDAO;
import mx.edu.polizamanager.modelo.Cliente;
import mx.edu.polizamanager.modelo.Vehiculo;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.regex.Pattern;

public class PanelVehiculos extends JPanel {
    private final VehiculoDAO dao = new VehiculoDAO();
    private final ClienteDAO clientes = new ClienteDAO();
    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JTextField serie = new JTextField(), placa = new JTextField();
    private final JTextField marca = new JTextField(), tipo = new JTextField(), buscar = new JTextField();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Cliente", "Serie", "Placa", "Marca", "Modelo"}, 0) {
        @Override public boolean isCellEditable(int fila, int col) { return false; }
    };
    private final JTable tabla = Estilo.prepararTabla(modelo);
    private List<Vehiculo> filas = List.of();
    private int idEditar = 0;

    public PanelVehiculos() {
        super(new BorderLayout(15, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JPanel form = Estilo.formulario("Datos del vehiculo");
        JPanel campos = Estilo.grilla();
        Estilo.campo(campos, 0, "Cliente *", cbCliente);
        Estilo.campo(campos, 1, "No. serie *", serie);
        Estilo.campo(campos, 2, "Placa *", placa);
        Estilo.campo(campos, 3, "Marca *", marca);
        Estilo.campo(campos, 4, "Modelo *", tipo);
        form.add(campos, BorderLayout.CENTER);
        JButton guardar = new JButton("Guardar"), nuevo = new JButton("Nuevo"), eliminar = new JButton("Eliminar");
        form.add(Estilo.botones(guardar, nuevo, eliminar), BorderLayout.SOUTH);
        guardar.addActionListener(e -> guardar()); nuevo.addActionListener(e -> limpiar());
        eliminar.addActionListener(e -> eliminar());
        JSplitPane dividido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, form,
                Estilo.tabla("Vehiculos registrados", buscar, new JScrollPane(tabla)));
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
        cbCliente.removeAllItems();
        for (Cliente c : clientes.listar()) cbCliente.addItem(c);
        filas = dao.listar();
        modelo.setRowCount(0);
        for (Vehiculo v : filas) {
            String nombre = "";
            for (int i = 0; i < cbCliente.getItemCount(); i++) {
                if (cbCliente.getItemAt(i).id() == v.clienteId()) nombre = cbCliente.getItemAt(i).nombre();
            }
            modelo.addRow(new Object[]{v.id(), nombre, v.numeroSerie(), v.placa(), v.marca(), v.modelo()});
        }
        limpiar();
    }

    private void seleccionar() {
        Vehiculo v = filas.get(tabla.convertRowIndexToModel(tabla.getSelectedRow()));
        idEditar = v.id(); serie.setText(v.numeroSerie()); placa.setText(v.placa());
        marca.setText(v.marca()); tipo.setText(v.modelo());
        for (int i = 0; i < cbCliente.getItemCount(); i++)
            if (cbCliente.getItemAt(i).id() == v.clienteId()) { cbCliente.setSelectedIndex(i); break; }
    }

    private void guardar() {
        try {
            Cliente c = (Cliente) cbCliente.getSelectedItem();
            dao.guardar(new Vehiculo(idEditar, c == null ? 0 : c.id(), serie.getText(),
                    placa.getText(), marca.getText(), tipo.getText()));
            cargar(); Estilo.avisar(this, "Vehiculo guardado correctamente.");
        } catch (RuntimeException ex) { Estilo.error(this, ex); }
    }

    private void eliminar() {
        if (idEditar == 0) { Estilo.avisar(this, "Seleccione un vehiculo."); return; }
        if (!Estilo.confirmar(this, "este vehiculo")) return;
        try { dao.eliminar(idEditar); cargar(); Estilo.avisar(this, "Vehiculo eliminado."); }
        catch (RuntimeException ex) { Estilo.error(this, ex); }
    }

    private void limpiar() {
        idEditar = 0; tabla.clearSelection(); serie.setText(""); placa.setText("");
        marca.setText(""); tipo.setText("");
        if (cbCliente.getItemCount() > 0) cbCliente.setSelectedIndex(0);
    }

    private void filtrar() {
        @SuppressWarnings("unchecked") TableRowSorter<DefaultTableModel> sorter =
                (TableRowSorter<DefaultTableModel>) tabla.getRowSorter();
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(buscar.getText().trim())));
    }
}
