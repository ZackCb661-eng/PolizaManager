package mx.edu.polizamanager.dao;

import mx.edu.polizamanager.config.Conexion;
import mx.edu.polizamanager.modelo.Catalogo;
import mx.edu.polizamanager.servicio.ReglasNegocio;
import java.sql.*;
import java.util.*;

public class CatalogoDAO {
    public List<Catalogo> aseguradoras() { return listar("SELECT id, nombre FROM aseguradoras ORDER BY nombre"); }
    public List<Catalogo> coberturas() { return listar("SELECT id, nombre FROM coberturas ORDER BY nombre"); }

    private List<Catalogo> listar(String sql) {
        List<Catalogo> datos = new ArrayList<>();
        try (Connection cn = Conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) datos.add(new Catalogo(rs.getInt(1), rs.getString(2)));
            return datos;
        } catch (SQLException e) { throw ReglasNegocio.errorSql(e); }
    }
}
