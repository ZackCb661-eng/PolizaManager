package mx.edu.polizamanager.modelo;

public record Catalogo(int id, String nombre) {
    @Override public String toString() { return nombre; }
}
