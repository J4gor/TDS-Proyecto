package es.umu.gastos.modelo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reparte el importe a partes iguales. Los céntimos sobrantes se asignan, de uno en uno, a los primeros participantes.
 */
public class RepartoEquitativo implements Reparto {

    @Override
    public boolean esValidoPara(List<Participante> participantes) {
        return true;
    }

    @Override
    public Map<Participante, Long> repartir(long importeCentimos, List<Participante> participantes) {

        long parte = importeCentimos / participantes.size();
        long sobrantes = importeCentimos % participantes.size();

        Map<Participante, Long> partes = new HashMap<>();

        for (Participante participante : participantes) {

            if (sobrantes > 0) {
                partes.put(participante, parte + 1);
                sobrantes--;
            } else {
                partes.put(participante, parte);
            }
        }

        return partes;
    }
}
