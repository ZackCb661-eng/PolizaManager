package mx.edu.polizamanager.dao;

import mx.edu.polizamanager.config.Conexion;
import mx.edu.polizamanager.modelo.Vehiculo;
import mx.edu.polizamanager.servicio.ReglasNegocio;
import mx.edu.polizamanager.servicio.Validaciones;
import java.sql.*;
import java.util.*;

public class VehiculoDAO {
    public List<Vehiculo> listar() {
        List<Vehiculo> datos = new ArrayList<>();
        String sql = "SELECT id, cliente_id, numero_serie, placa, marca, modelo FROM vehiculos ORDER BY id DESC";
        try (Connection cn = Conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) datos.add(new Vehiculo(rs.getInt("id"), rs.getInt("cliente_id"),
                    rs.getString("numero_serie"), rs.getString("placa"),
                    rs.getString("marca"), rs.getString("modelo")));
            return datos;
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }

    public void guardar(Vehiculo v) {
        Validaciones.vehiculo(v);
        boolean nuevo = v.id() == 0;
        String sql = nuevo
                ? "INSERT INTO vehiculos(cliente_id, numero_serie, placa, marca, modelo) VALUES (?, ?, ?, ?, ?)"
                : "UPDATE vehiculos SET cliente_id=?, numero_serie=?, placa=?, marca=?, modelo=? WHERE id=?";
        try (Connection cn = Conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, v.clienteId());
            ps.setString(2, v.numeroSerie().trim().toUpperCase(Locale.ROOT));
            ps.setString(3, v.placa().trim().toUpperCase(Locale.ROOT));
            ps.setString(4, v.marca().trim());
            ps.setString(5, v.modelo().trim());
            if (!nuevo) ps.setInt(6, v.id());
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("El vehiculo ya no existe.");
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }

    public void eliminar(int id) {
        try (Connection cn = Conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM vehiculos WHERE id=?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("El vehiculo ya no existe.");
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }
}
