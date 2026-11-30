package mx.edu.polizamanager.dao;

import mx.edu.polizamanager.config.Conexion;
import mx.edu.polizamanager.modelo.Poliza;
import mx.edu.polizamanager.servicio.ReglasNegocio;
import mx.edu.polizamanager.servicio.Validaciones;
import java.sql.*;
import java.util.*;

public class PolizaDAO {
    public List<Poliza> listar() {
        List<Poliza> datos = new ArrayList<>();
        String sql = """
            SELECT p.id,p.numero_poliza,p.cliente_id,p.vehiculo_id,p.aseguradora_id,
              p.fecha_inicio,p.fecha_vencimiento,
              (SELECT pc.cobertura_id FROM poliza_cobertura pc WHERE pc.poliza_id=p.id
               ORDER BY pc.cobertura_id LIMIT 1) AS cobertura_id
            FROM polizas p ORDER BY p.id DESC
            """;
        try (Connection cn = Conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) datos.add(new Poliza(rs.getInt("id"), rs.getString("numero_poliza"),
                    rs.getInt("cliente_id"), rs.getInt("vehiculo_id"), rs.getInt("aseguradora_id"),
                    rs.getInt("cobertura_id"), rs.getDate("fecha_inicio").toLocalDate(),
                    rs.getDate("fecha_vencimiento").toLocalDate()));
            return datos;
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }

    public void guardar(Poliza p) {
        Validaciones.poliza(p);
        try (Connection cn = Conexion.abrir()) {
            cn.setAutoCommit(false);
            try {
                verificarPropietario(cn, p);
                int id = p.id() == 0 ? insertar(cn, p) : actualizar(cn, p);
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM poliza_cobertura WHERE poliza_id=?")) {
                    ps.setInt(1, id); ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO poliza_cobertura(poliza_id,cobertura_id) VALUES (?,?)")) {
                    ps.setInt(1, id); ps.setInt(2, p.coberturaId()); ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException | RuntimeException e) {
                try { cn.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                if (e instanceof SQLException sqlError) throw ReglasNegocio.errorSql(sqlError);
                throw (RuntimeException) e;
            }
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }

    private void verificarPropietario(Connection cn, Poliza p) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id FROM vehiculos WHERE id=? AND cliente_id=?")) {
            ps.setInt(1, p.vehiculoId()); ps.setInt(2, p.clienteId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException(
                        "El vehiculo no pertenece al cliente indicado.");
            }
        }
    }

    private int insertar(Connection cn, Poliza p) throws SQLException {
        String sql = "INSERT INTO polizas(numero_poliza,cliente_id,vehiculo_id,aseguradora_id,fecha_inicio,fecha_vencimiento) " +
                     "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            parametros(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("No se devolvio el identificador de la poliza.");
                return keys.getInt(1);
            }
        }
    }

    private int actualizar(Connection cn, Poliza p) throws SQLException {
        String sql = "UPDATE polizas SET numero_poliza=?,cliente_id=?,vehiculo_id=?," +
                     "aseguradora_id=?,fecha_inicio=?,fecha_vencimiento=? WHERE id=?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            parametros(ps, p); ps.setInt(7, p.id());
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("La poliza ya no existe.");
            return p.id();
        }
    }

    private void parametros(PreparedStatement ps, Poliza p) throws SQLException {
        ps.setString(1, p.numeroPoliza().trim().toUpperCase(Locale.ROOT));
        ps.setInt(2, p.clienteId()); ps.setInt(3, p.vehiculoId()); ps.setInt(4, p.aseguradoraId());
        ps.setDate(5, java.sql.Date.valueOf(p.inicio())); ps.setDate(6, java.sql.Date.valueOf(p.vencimiento()));
    }

    public void eliminar(int id) {
        try (Connection cn = Conexion.abrir()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement pc = cn.prepareStatement(
                        "DELETE FROM poliza_cobertura WHERE poliza_id=?")) {
                    pc.setInt(1, id); pc.executeUpdate();
                }
                try (PreparedStatement p = cn.prepareStatement("DELETE FROM polizas WHERE id=?")) {
                    p.setInt(1, id);
                    if (p.executeUpdate() != 1) throw new IllegalArgumentException("La poliza ya no existe.");
                }
                cn.commit();
            } catch (SQLException | RuntimeException e) {
                try { cn.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                if (e instanceof SQLException sqlError) throw ReglasNegocio.errorSql(sqlError);
                throw (RuntimeException) e;
            }
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }
}
