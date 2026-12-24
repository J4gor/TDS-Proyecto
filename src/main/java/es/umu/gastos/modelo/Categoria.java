package es.umu.gastos.modelo;

public class Categoria {
    private final String nombre;

    public Categoria(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Escribe un nombre para la categoría.");
        }
        this.nombre = nombre.strip();
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
