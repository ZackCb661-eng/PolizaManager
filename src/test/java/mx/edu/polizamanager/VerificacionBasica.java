package mx.edu.polizamanager;

import mx.edu.polizamanager.modelo.*;
import mx.edu.polizamanager.servicio.Validaciones;
import java.time.LocalDate;

public class VerificacionBasica {
    private static int comprobaciones = 0;

    public static void main(String[] args) {
        Validaciones.cliente(new Cliente(0, "Ana Perez", "9981000000", "ana@ejemplo.com"));
        exito("Cliente valido");
        errorEsperado(() -> Validaciones.cliente(new Cliente(0, " ", "", "")), "RN11");
        Validaciones.vehiculo(new Vehiculo(0, 1, "3N1AB7AP1KY123456", "ABC-123", "Nissan", "Versa"));
        exito("Vehiculo valido");
        errorEsperado(() -> Validaciones.vehiculo(new Vehiculo(0, 1, "", "A", "Nissan", "Versa")), "RN05");
        Poliza correcta = new Poliza(0, "POL-001", 1, 1, 1, 1,
                LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1));
        Validaciones.poliza(correcta); exito("Poliza valida");
        errorEsperado(() -> Validaciones.poliza(new Poliza(0, "POL-002", 1, 1, 1, 0,
                correcta.inicio(), correcta.vencimiento())), "RN12");
        errorEsperado(() -> Validaciones.poliza(new Poliza(0, "POL-003", 1, 1, 1, 1,
                correcta.inicio(), correcta.inicio())), "RN03");
        LocalDate hoy = LocalDate.of(2026, 11, 29);
        verificar("VENCIDA", Validaciones.estado(hoy.minusYears(1), hoy.minusDays(1), hoy));
        verificar("VIGENTE", Validaciones.estado(hoy.minusMonths(1), hoy.plusDays(90), hoy));
        verificar("POR VENCER", Validaciones.estado(hoy.minusDays(1), hoy.plusDays(10), hoy));
        verificar("POR INICIAR", Validaciones.estado(hoy.plusDays(5), hoy.plusMonths(6), hoy));
        System.out.println("OK: " + comprobaciones + " verificaciones sin MySQL.");
    }

    private static void errorEsperado(Runnable funcion, String etiqueta) {
        try { funcion.run(); throw new AssertionError("Se esperaba un error: " + etiqueta); }
        catch (IllegalArgumentException ex) { exito("Validacion " + etiqueta); }
    }
    private static void verificar(String esperado, String actual) {
        if (!esperado.equals(actual)) throw new AssertionError(esperado + " != " + actual);
        exito("Estado " + esperado);
    }
    private static void exito(String mensaje) { comprobaciones++; System.out.println("[OK] " + mensaje); }
}
