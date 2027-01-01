package es.umu.gastos.modelo;

import java.util.Objects;

/**
 * Persona de una cuenta compartida, identificada por su nombre.
 */
public class Participante {

    private final int id;
    private final String nombre;

    public Participante(String nombre) {
        this(0, nombre);
    }

    public Participante(int id, String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del participante es obligatorio");
        }

        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre.toLowerCase());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Participante otro = (Participante) obj;
        return nombre.toLowerCase().equals(otro.nombre.toLowerCase());
    }

    @Override
    public String toString() {
        return nombre;
    }
}
