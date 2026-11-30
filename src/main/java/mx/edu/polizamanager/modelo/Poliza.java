package mx.edu.polizamanager.modelo;

import java.time.LocalDate;

public record Poliza(int id, String numeroPoliza, int clienteId, int vehiculoId,
                     int aseguradoraId, int coberturaId, LocalDate inicio, LocalDate vencimiento) {
}
