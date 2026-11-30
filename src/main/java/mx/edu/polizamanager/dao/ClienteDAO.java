package mx.edu.polizamanager.dao;

import mx.edu.polizamanager.config.Conexion;
import mx.edu.polizamanager.modelo.Cliente;
import mx.edu.polizamanager.servicio.ReglasNegocio;
import mx.edu.polizamanager.servicio.Validaciones;
import java.sql.*;
import java.util.*;

public class ClienteDAO {
    public List<Cliente> listar() {
        List<Cliente> datos = new ArrayList<>();
        String sql = "SELECT id, nombre, telefono, correo FROM clientes ORDER BY id DESC";
        try (Connection cn = Conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) datos.add(new Cliente(rs.getInt("id"), rs.getString("nombre"),
                    rs.getString("telefono"), rs.getString("correo")));
            return datos;
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }

    public void guardar(Cliente c) {
        Validaciones.cliente(c);
        boolean nuevo = c.id() == 0;
        String sql = nuevo
                ? "INSERT INTO clientes(nombre, telefono, correo) VALUES (?, ?, ?)"
                : "UPDATE clientes SET nombre=?, telefono=?, correo=? WHERE id=?";
        try (Connection cn = Conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.nombre().trim());
            ps.setString(2, c.telefono() == null ? "" : c.telefono().trim());
            ps.setString(3, c.correo() == null ? "" : c.correo().trim());
            if (!nuevo) ps.setInt(4, c.id());
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("El cliente ya no existe.");
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM clientes WHERE id=?";
        try (Connection cn = Conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("El cliente ya no existe.");
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }
}
