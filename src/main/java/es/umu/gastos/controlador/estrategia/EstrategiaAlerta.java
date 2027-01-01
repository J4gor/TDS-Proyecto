package es.umu.gastos.controlador.estrategia;

import java.time.LocalDateTime;
import java.util.List;

import es.umu.gastos.modelo.Categoria;
import es.umu.gastos.modelo.Gasto;

/**
 * Define el algoritmo temporal utilizado para calcular el gasto de una alerta.
 */
public interface EstrategiaAlerta {

    long calcularGasto(List<Gasto> gastos, Categoria categoria, LocalDateTime fechaReferencia);

    LocalDateTime obtenerInicioPeriodo(LocalDateTime fechaReferencia);

    LocalDateTime obtenerFinPeriodo(LocalDateTime fechaReferencia);

    String getTipo();
}
