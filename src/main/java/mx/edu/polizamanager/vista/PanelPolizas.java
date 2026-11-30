package mx.edu.polizamanager.vista;

import mx.edu.polizamanager.dao.*;
import mx.edu.polizamanager.modelo.*;
import mx.edu.polizamanager.servicio.Validaciones;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class PanelPolizas extends JPanel {
    private final PolizaDAO dao = new PolizaDAO();
    private final ClienteDAO clientes = new ClienteDAO();
    private final VehiculoDAO vehiculos = new VehiculoDAO();
    private final CatalogoDAO catalogos = new CatalogoDAO();
    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JComboBox<Vehiculo> cbVehiculo = new JComboBox<>();
    private final JComboBox<Catalogo> cbAseguradora = new JComboBox<>();
    private final JComboBox<Catalogo> cbCobertura = new JComboBox<>();
    private final JTextField numero = new JTextField(), inicio = new JTextField(), vence = new JTextField();
    private final JTextField buscar = new JTextField();
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{
            "ID", "Poliza", "Cliente", "Vehiculo", "Inicio", "Vencimiento", "Estado", "Cobertura"}, 0) {
        @Override public boolean isCellEditable(int f, int c) { return false; }
    };
    private final JTable tabla = Estilo.prepararTabla(modelo);
    private List<Poliza> filas = List.of();
    private List<Vehiculo> todosVehiculos = List.of();
    private boolean cargando = false;
    private int idEditar = 0;

    public PanelPolizas() {
        super(new BorderLayout(15, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JPanel form = Estilo.formulario("Datos de la poliza");
        JPanel campos = Estilo.grilla();
        Estilo.campo(campos, 0, "Numero *", numero);
        Estilo.campo(campos, 1, "Cliente *", cbCliente);
        Estilo.campo(campos, 2, "Vehiculo *", cbVehiculo);
        Estilo.campo(campos, 3, "Aseguradora *", cbAseguradora);
        Estilo.campo(campos, 4, "Cobertura *", cbCobertura);
        Estilo.campo(campos, 5, "Inicio (AAAA-MM-DD) *", inicio);
        Estilo.campo(campos, 6, "Fin (AAAA-MM-DD) *", vence);
        form.add(campos, BorderLayout.CENTER);
        JButton guardar = new JButton("Guardar"), nuevo = new JButton("Nuevo"), eliminar = new JButton("Eliminar");
        form.add(Estilo.botones(guardar, nuevo, eliminar), BorderLayout.SOUTH);
        guardar.addActionListener(e -> guardar()); nuevo.addActionListener(e -> limpiar());
        eliminar.addActionListener(e -> eliminar());
        cbCliente.addActionListener(e -> { if (!cargando) actualizarVehiculos(); });
        JSplitPane dividido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, form,
                Estilo.tabla("Polizas y vigencia", buscar, new JScrollPane(tabla)));
        dividido.setResizeWeight(0.37); dividido.setBorder(null); dividido.setDividerSize(8);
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
        cargando = true;
        try {
            cbCliente.removeAllItems();
            for (Cliente c : clientes.listar()) cbCliente.addItem(c);
            todosVehiculos = vehiculos.listar();
            cbAseguradora.removeAllItems();
            for (Catalogo c : catalogos.aseguradoras()) cbAseguradora.addItem(c);
            cbCobertura.removeAllItems();
            for (Catalogo c : catalogos.coberturas()) cbCobertura.addItem(c);
            filas = dao.listar();
            modelo.setRowCount(0);
            Map<Integer, String> clientesNombres = new HashMap<>(), vehiculosNombres = new HashMap<>(), coberturaNombres = new HashMap<>();
            for (int i = 0; i < cbCliente.getItemCount(); i++) {
                Cliente c = cbCliente.getItemAt(i); clientesNombres.put(c.id(), c.nombre());
            }
            for (Vehiculo v : todosVehiculos) vehiculosNombres.put(v.id(), v.placa());
            for (int i = 0; i < cbCobertura.getItemCount(); i++) {
                Catalogo c = cbCobertura.getItemAt(i); coberturaNombres.put(c.id(), c.nombre());
            }
            for (Poliza p : filas) modelo.addRow(new Object[]{p.id(), p.numeroPoliza(),
                    clientesNombres.getOrDefault(p.clienteId(), "?"),
                    vehiculosNombres.getOrDefault(p.vehiculoId(), "?"),
                    p.inicio(), p.vencimiento(), Validaciones.estado(p.inicio(), p.vencimiento(), LocalDate.now()),
                    coberturaNombres.getOrDefault(p.coberturaId(), "?")});
            actualizarVehiculos();
            limpiar();
        } finally { cargando = false; }
    }

    private void actualizarVehiculos() {
        Cliente cliente = (Cliente) cbCliente.getSelectedItem();
        cbVehiculo.removeAllItems();
        if (cliente == null) return;
        for (Vehiculo v : todosVehiculos) if (v.clienteId() == cliente.id()) cbVehiculo.addItem(v);
    }

    private void seleccionar() {
        Poliza p = filas.get(tabla.convertRowIndexToModel(tabla.getSelectedRow()));
        idEditar = p.id(); numero.setText(p.numeroPoliza());
        inicio.setText(p.inicio().toString()); vence.setText(p.vencimiento().toString());
        seleccionarCliente(p.clienteId());
        for (int i = 0; i < cbVehiculo.getItemCount(); i++)
            if (cbVehiculo.getItemAt(i).id() == p.vehiculoId()) { cbVehiculo.setSelectedIndex(i); break; }
        seleccionarCatalogo(cbAseguradora, p.aseguradoraId());
        seleccionarCatalogo(cbCobertura, p.coberturaId());
    }

    private void seleccionarCliente(int id) {
        for (int i = 0; i < cbCliente.getItemCount(); i++) {
            if (cbCliente.getItemAt(i).id() == id) {
                cbCliente.setSelectedIndex(i); actualizarVehiculos(); break;
            }
        }
    }

    private void seleccionarCatalogo(JComboBox<Catalogo> cb, int id) {
        for (int i = 0; i < cb.getItemCount(); i++)
            if (cb.getItemAt(i).id() == id) { cb.setSelectedIndex(i); break; }
    }

    private void guardar() {
        try {
            Cliente c = (Cliente) cbCliente.getSelectedItem();
            Vehiculo v = (Vehiculo) cbVehiculo.getSelectedItem();
            Catalogo a = (Catalogo) cbAseguradora.getSelectedItem();
            Catalogo cobertura = (Catalogo) cbCobertura.getSelectedItem();
            LocalDate fechaInicio = LocalDate.parse(inicio.getText().trim());
            LocalDate fechaFin = LocalDate.parse(vence.getText().trim());
            dao.guardar(new Poliza(idEditar, numero.getText(), c == null ? 0 : c.id(),
                    v == null ? 0 : v.id(), a == null ? 0 : a.id(),
                    cobertura == null ? 0 : cobertura.id(), fechaInicio, fechaFin));
            cargar(); Estilo.avisar(this, "Poliza y cobertura guardadas.");
        } catch (DateTimeParseException e) {
            Estilo.avisar(this, "Use el formato de fecha AAAA-MM-DD, por ejemplo 2026-11-29.");
        } catch (RuntimeException ex) { Estilo.error(this, ex); }
    }

    private void eliminar() {
        if (idEditar == 0) { Estilo.avisar(this, "Seleccione una poliza."); return; }
        if (!Estilo.confirmar(this, "esta poliza")) return;
        try { dao.eliminar(idEditar); cargar(); Estilo.avisar(this, "Poliza eliminada."); }
        catch (RuntimeException ex) { Estilo.error(this, ex); }
    }

    private void limpiar() {
        idEditar = 0; tabla.clearSelection(); numero.setText("");
        inicio.setText(LocalDate.now().toString());
        vence.setText(LocalDate.now().plusYears(1).toString());
        if (cbCliente.getItemCount() > 0) cbCliente.setSelectedIndex(0);
        if (cbAseguradora.getItemCount() > 0) cbAseguradora.setSelectedIndex(0);
        if (cbCobertura.getItemCount() > 0) cbCobertura.setSelectedIndex(0);
        actualizarVehiculos();
    }

    private void filtrar() {
        @SuppressWarnings("unchecked") TableRowSorter<DefaultTableModel> sorter =
                (TableRowSorter<DefaultTableModel>) tabla.getRowSorter();
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(buscar.getText().trim())));
    }
}
