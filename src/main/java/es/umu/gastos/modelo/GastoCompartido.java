package es.umu.gastos.modelo;

import java.time.LocalDateTime;

/**
 * Gasto de una cuenta compartida, pagado por uno de sus participantes.
 */
public class GastoCompartido extends Gasto {

    private final Participante pagador;

    public GastoCompartido(long importeCentimos, LocalDateTime fecha, Categoria categoria, Participante pagador) {
        this(0, importeCentimos, fecha, categoria, pagador);
    }

    public GastoCompartido(int id, long importeCentimos, LocalDateTime fecha, Categoria categoria, Participante pagador) {

        super(id, importeCentimos, fecha, categoria);

        if (pagador == null) {
            throw new IllegalArgumentException("El pagador es obligatorio");
        }

        this.pagador = pagador;
    }

    public Participante getPagador() {
        return pagador;
    }

    @Override
    public String toString() {
        return super.toString() + " - pagado por " + pagador.getNombre();
    }
}
