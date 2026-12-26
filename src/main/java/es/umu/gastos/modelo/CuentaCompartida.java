package es.umu.gastos.modelo;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Cuenta de gasto que agrupa a las personas que comparten unos gastos.
 */
public class CuentaCompartida {

    private final int id;
    private final String nombre;
    private final List<Participante> participantes;

    public CuentaCompartida(String nombre, List<String> nombresParticipantes) {
        this(0, nombre, crearParticipantes(nombresParticipantes));
    }

    public CuentaCompartida(int id, String nombre, List<Participante> participantes) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la cuenta es obligatorio");
        }

        if (participantes == null || participantes.size() < 2) {
            throw new IllegalArgumentException("La cuenta debe tener al menos dos participantes");
        }

        if (participantes.stream().distinct().count() < participantes.size()) {
            throw new IllegalArgumentException("No puede haber dos participantes con el mismo nombre");
        }

        this.id = id;
        this.nombre = nombre;
        this.participantes = List.copyOf(participantes);
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Participante> getParticipantes() {
        return participantes;
    }

    private static List<Participante> crearParticipantes(List<String> nombres) {

        if (nombres == null) {
            throw new IllegalArgumentException("Los participantes son obligatorios");
        }

        return nombres.stream()
                .map(nombre -> new Participante(nombre))
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return nombre;
    }
}
