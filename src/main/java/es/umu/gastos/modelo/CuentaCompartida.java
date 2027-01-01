package es.umu.gastos.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cuenta de gasto que agrupa a las personas que comparten unos gastos.
 */
public class CuentaCompartida {

    private final int id;
    private final String nombre;
    private final List<Participante> participantes;
    private final Reparto reparto;
    private final List<GastoCompartido> gastos;

    public CuentaCompartida(String nombre, List<String> nombresParticipantes) {
        this(0, nombre, crearParticipantes(nombresParticipantes), new RepartoEquitativo());
    }

    public CuentaCompartida(String nombre, List<String> nombresParticipantes, List<Integer> porcentajes) {
        this(0, nombre, crearParticipantes(nombresParticipantes), new RepartoPorcentajes(porcentajes));
    }

    public CuentaCompartida(int id, String nombre, List<Participante> participantes, Reparto reparto) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la cuenta es obligatorio");
        }

        if (participantes == null || participantes.size() < 2) {
            throw new IllegalArgumentException("La cuenta debe tener al menos dos participantes");
        }

        if (participantes.stream().distinct().count() < participantes.size()) {
            throw new IllegalArgumentException("No puede haber dos participantes con el mismo nombre");
        }

        if (reparto == null) {
            throw new IllegalArgumentException("El reparto es obligatorio");
        }

        if (!reparto.esValidoPara(participantes)) {
            throw new IllegalArgumentException("Cada participante debe tener su porcentaje");
        }

        this.id = id;
        this.nombre = nombre;
        this.participantes = List.copyOf(participantes);
        this.reparto = reparto;
        this.gastos = new ArrayList<>();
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

    public List<GastoCompartido> getGastos() {
        return List.copyOf(gastos);
    }

    public GastoCompartido registrarGasto(long importeCentimos, LocalDateTime fecha, Categoria categoria, Participante pagador) {

        GastoCompartido gasto = new GastoCompartido(importeCentimos, fecha, categoria, pagador);

        if (!participantes.contains(pagador)) {
            throw new IllegalArgumentException("El pagador no pertenece a la cuenta");
        }

        gastos.add(gasto);
        return gasto;
    }

    public Map<Participante, Long> calcularPartes(GastoCompartido gasto) {
        return reparto.repartir(gasto.getImporteCentimos(), participantes);
    }

    public Map<Participante, Long> calcularSaldos() {

        Map<Participante, Long> saldos = new HashMap<>();
        participantes.forEach(participante -> saldos.put(participante, calcularSaldo(participante)));

        return saldos;
    }

    private long calcularSaldo(Participante participante) {

        long pagado = gastos.stream()
                .filter(gasto -> gasto.getPagador().equals(participante))
                .mapToLong(gasto -> gasto.getImporteCentimos())
                .sum();

        long asumido = gastos.stream()
                .mapToLong(gasto -> calcularPartes(gasto).get(participante))
                .sum();

        return pagado - asumido;
    }

    private static List<Participante> crearParticipantes(List<String> nombres) {

        if (nombres == null) {
            throw new IllegalArgumentException("Los participantes son obligatorios");
        }

        return nombres.stream()
                .map(nombre -> new Participante(nombre))
                .collect(Collectors.toList());
    }
    
    public List<Integer> porcentajes() {

        if (reparto instanceof RepartoPorcentajes p) {
            return p.getCentesimas();
        }

        return List.of();
    }
    
    public void recuperarGasto(GastoCompartido gasto) {

        if (!nombre.equals(gasto.getCuenta()) || !participantes.contains(gasto.getPagador())) {
            throw new IllegalArgumentException("El gasto no pertenece a esta cuenta");
        }

        gastos.add(gasto);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
