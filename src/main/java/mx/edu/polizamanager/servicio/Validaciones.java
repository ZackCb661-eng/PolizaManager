package mx.edu.polizamanager.servicio;

import mx.edu.polizamanager.modelo.*;
import java.time.LocalDate;

public final class Validaciones {
    public static final int DIAS_AVISO = 30;
    private Validaciones() { }

    public static void cliente(Cliente c) {
        if (c == null || vacio(c.nombre()))
            throw new IllegalArgumentException("El nombre del cliente es obligatorio (RN11).");
        if (c.nombre().trim().length() > 120)
            throw new IllegalArgumentException("El nombre no puede superar 120 caracteres.");
        if (!vacio(c.correo()) && !c.correo().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("El correo no tiene un formato valido.");
    }

    public static void vehiculo(Vehiculo v) {
        if (v == null || v.clienteId() <= 0 || vacio(v.numeroSerie()) ||
                vacio(v.placa()) || vacio(v.marca()) || vacio(v.modelo()))
            throw new IllegalArgumentException("Complete cliente, serie, placa, marca y modelo.");
        if (v.numeroSerie().trim().length() > 30)
            throw new IllegalArgumentException("La serie no puede superar 30 caracteres.");
    }

    public static void poliza(Poliza p) {
        if (p == null || vacio(p.numeroPoliza()) || p.clienteId() <= 0 ||
                p.vehiculoId() <= 0 || p.aseguradoraId() <= 0 || p.coberturaId() <= 0)
            throw new IllegalArgumentException("La poliza requiere numero, cliente, vehiculo, aseguradora y cobertura (RN01, RN07, RN12).");
        if (p.inicio() == null || p.vencimiento() == null)
            throw new IllegalArgumentException("Indique las fechas de inicio y vencimiento (RN02).");
        if (!p.vencimiento().isAfter(p.inicio()))
            throw new IllegalArgumentException("El vencimiento debe ser posterior al inicio (RN03).");
    }

    public static String estado(LocalDate inicio, LocalDate vencimiento, LocalDate hoy) {
        if (inicio == null || vencimiento == null || hoy == null)
            throw new IllegalArgumentException("Las fechas no pueden estar vacias.");
        if (vencimiento.isBefore(hoy)) return "VENCIDA";
        if (inicio.isAfter(hoy)) return "POR INICIAR";
        if (!vencimiento.isAfter(hoy.plusDays(DIAS_AVISO))) return "POR VENCER";
        return "VIGENTE";
    }

    private static boolean vacio(String s) { return s == null || s.isBlank(); }
}
