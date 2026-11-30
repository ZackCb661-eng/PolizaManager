package mx.edu.polizamanager.modelo;

public record Vehiculo(int id, int clienteId, String numeroSerie, String placa,
                       String marca, String modelo) {
    @Override public String toString() { return id + " · " + placa + " / " + marca + " " + modelo; }
}
