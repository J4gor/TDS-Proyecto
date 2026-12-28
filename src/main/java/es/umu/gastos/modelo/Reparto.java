package es.umu.gastos.modelo;

import java.util.List;
import java.util.Map;

/**
 * Forma de repartir el importe de un gasto entre los participantes de una cuenta.
 */
public interface Reparto {

    boolean esValidoPara(List<Participante> participantes);

    Map<Participante, Long> repartir(long importeCentimos, List<Participante> participantes);
}
