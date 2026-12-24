package es.umu.gastos.modelo;

public class Categoria {
    private final String nombre;
    private final int id;

    public Categoria(String nombre) {
        this(0, nombre);
    }

    public Categoria(int id, String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Escribe un nombre para la categoría.");
        }

        this.id = id;
        this.nombre = nombre.strip();
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
    
    public int getId() {
        return id;
    }
}
