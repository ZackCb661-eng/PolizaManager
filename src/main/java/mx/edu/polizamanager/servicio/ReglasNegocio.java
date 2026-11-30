package mx.edu.polizamanager.servicio;

import java.sql.SQLException;

public final class ReglasNegocio {
    private ReglasNegocio() { }

    public static RuntimeException errorSql(SQLException e) {
        String estado = e.getSQLState();
        if ("23000".equals(estado)) {
            int codigo = e.getErrorCode();
            if (codigo == 1062) return new IllegalArgumentException(
                    "Ya existe un registro con ese numero de serie o numero de poliza.", e);
            if (codigo == 1451) return new IllegalArgumentException(
                    "No se puede eliminar: el registro esta relacionado con otro dato.", e);
            if (codigo == 1452) return new IllegalArgumentException(
                    "No existe uno de los registros relacionados. Actualice la lista.", e);
        }
        return new IllegalStateException("Error en MySQL: " + e.getMessage(), e);
    }
}
