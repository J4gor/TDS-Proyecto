package es.umu.gastos.controlador.estrategia;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import es.umu.gastos.modelo.Categoria;
import es.umu.gastos.modelo.Gasto;

public class EstrategiaSemanal implements EstrategiaAlerta {

    @Override
    public long calcularGasto(List<Gasto> gastos, Categoria categoria, LocalDateTime fechaReferencia) {
        LocalDateTime inicio = obtenerInicioPeriodo(fechaReferencia);
        LocalDateTime fin = obtenerFinPeriodo(fechaReferencia);
        return gastos.stream()
                .filter(g -> !g.getFecha().isBefore(inicio) && g.getFecha().isBefore(fin))
                .filter(g -> categoria == null || g.getCategoria().getId() == categoria.getId())
                .mapToLong(Gasto::getImporteCentimos)
                .sum();
    }

    @Override
    public LocalDateTime obtenerInicioPeriodo(LocalDateTime fechaReferencia) {
        return fechaReferencia.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
    }

    @Override
    public LocalDateTime obtenerFinPeriodo(LocalDateTime fechaReferencia) {
        return obtenerInicioPeriodo(fechaReferencia).plusWeeks(1);
    }

    @Override
    public String getTipo() {
        return "SEMANAL";
    }
}
