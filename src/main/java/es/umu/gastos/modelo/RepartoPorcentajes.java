package es.umu.gastos.modelo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reparte el importe según el porcentaje de cada participante, en el mismo orden que los participantes de la cuenta.
 * Los porcentajes se indican en centésimas: 3333 es un 33,33%.
 */
public class RepartoPorcentajes implements Reparto {

    private static final int TOTAL_CENTESIMAS = 10000;

    private final List<Integer> centesimas;

    public RepartoPorcentajes(List<Integer> centesimas) {

        if (centesimas == null) {
            throw new IllegalArgumentException("Los porcentajes son obligatorios");
        }

        if (centesimas.stream().anyMatch(porcentaje -> porcentaje < 0)) {
            throw new IllegalArgumentException("Los porcentajes no pueden ser negativos");
        }

        if (centesimas.stream().mapToLong(porcentaje -> porcentaje).sum() != TOTAL_CENTESIMAS) {
            throw new IllegalArgumentException("Los porcentajes deben sumar exactamente el 100%");
        }

        this.centesimas = List.copyOf(centesimas);
    }

    @Override
    public boolean esValidoPara(List<Participante> participantes) {
        return centesimas.size() == participantes.size();
    }

    @Override
    public Map<Participante, Long> repartir(long importeCentimos, List<Participante> participantes) {

        Map<Participante, Long> partes = new HashMap<>();
        long sobrantes = importeCentimos;

        for (int i = 0; i < participantes.size(); i++) {
            long parte = importeCentimos * centesimas.get(i) / TOTAL_CENTESIMAS;
            partes.put(participantes.get(i), parte);
            sobrantes = sobrantes - parte;
        }

        for (int i = 0; sobrantes > 0; i++) {

            if (centesimas.get(i) > 0) {
                Participante participante = participantes.get(i);
                partes.put(participante, partes.get(participante) + 1);
                sobrantes--;
            }
        }

        return partes;
    }
    
    public List<Integer> getCentesimas() {
        return centesimas;
    }
    
}
