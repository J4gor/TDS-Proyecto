package es.umu.gastos.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Gasto {

    private final int id;
    private long importeCentimos;
    private LocalDateTime fecha;
    private Categoria categoria;

    public Gasto(long importeCentimos, LocalDateTime fecha, Categoria categoria) {

        this(0, importeCentimos, fecha, categoria);
    }

    public Gasto(int id, long importeCentimos, LocalDateTime fecha, Categoria categoria) {

        this.id = id;
        modificar(importeCentimos, fecha, categoria);
    }

    public int getId() {
        return id;
    }

    public long getImporteCentimos() {
        return importeCentimos;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public Categoria getCategoria() {
        return categoria;
    }
    
    public double getImporte() {
        return importeCentimos / 100.0;
    }

    public LocalDate getFechaGasto() {
        return fecha.toLocalDate();
    }

    public void modificar(long importeCentimos, LocalDateTime fecha,
                          Categoria categoria) {

        if (importeCentimos <= 0) {
            throw new IllegalArgumentException("El importe debe ser positivo");
        }

        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }

        if (categoria == null) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }

        this.importeCentimos = importeCentimos;
        this.fecha = fecha;
        this.categoria = categoria;
    }

    @Override
    public String toString() {
        return id + " - " + importeCentimos / 100.0 + " € - "
                + fecha + " - " + categoria.getNombre();
    }
    
}