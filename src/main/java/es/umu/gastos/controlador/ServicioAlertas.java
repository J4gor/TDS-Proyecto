package es.umu.gastos.controlador;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import es.umu.gastos.modelo.Alerta;
import es.umu.gastos.modelo.Gasto;
import es.umu.gastos.modelo.Notificacion;
import es.umu.gastos.persistencia.AlertaRepository;
import es.umu.gastos.persistencia.NotificacionRepository;

/**
 * Comprueba las alertas configuradas y registra una notificación cuando
 * el gasto acumulado supera el límite de su periodo.
 */
public class ServicioAlertas {

    private final AlertaRepository repositorioAlertas;
    private final NotificacionRepository repositorioNotificaciones;

    public ServicioAlertas(AlertaRepository repositorioAlertas,
                           NotificacionRepository repositorioNotificaciones) {
        if (repositorioAlertas == null || repositorioNotificaciones == null) {
            throw new IllegalArgumentException("Los repositorios son obligatorios");
        }

        this.repositorioAlertas = repositorioAlertas;
        this.repositorioNotificaciones = repositorioNotificaciones;
    }

    /**
     * Comprueba todas las alertas para la fecha indicada.
     *
     * @param gastos gastos que se tendrán en cuenta en el cálculo
     * @param fechaReferencia fecha utilizada para determinar el periodo
     * @return notificaciones nuevas que se han guardado correctamente
     */
    public List<Notificacion> comprobarAlertas(List<Gasto> gastos,
                                               LocalDateTime fechaReferencia) {
        if (gastos == null) {
            throw new IllegalArgumentException("La lista de gastos no puede ser null");
        }
        if (fechaReferencia == null) {
            throw new IllegalArgumentException("La fecha de referencia es obligatoria");
        }

        List<Notificacion> generadas = new ArrayList<>();

        for (Alerta alerta : repositorioAlertas.buscarTodas()) {
            LocalDateTime inicioPeriodo =
                    alerta.getEstrategia().obtenerInicioPeriodo(fechaReferencia);

            long gastoAcumulado = alerta.calcularGasto(gastos, fechaReferencia);

            if (gastoAcumulado > alerta.getLimiteCentimos()
                    && !repositorioNotificaciones.existeParaPeriodo(
                            alerta.getId(), inicioPeriodo)) {

                String mensaje = crearMensaje(alerta, gastoAcumulado);

                Notificacion notificacion = new Notificacion(
                        alerta.getId(),
                        inicioPeriodo,
                        gastoAcumulado,
                        fechaReferencia,
                        mensaje);

                if (repositorioNotificaciones.guardar(notificacion)) {
                    generadas.add(notificacion);
                }
            }
        }

        return generadas;
    }

    private String crearMensaje(Alerta alerta, long gastoAcumulado) {
        String alcance = alerta.getCategoria() == null
                ? "Todos los gastos"
                : "Categoría " + alerta.getCategoria().getNombre();

        return alcance + ": has superado el límite "
                + formatearEuros(alerta.getLimiteCentimos())
                + " € (gasto acumulado: "
                + formatearEuros(gastoAcumulado) + " €).";
    }

    private String formatearEuros(long centimos) {
        return BigDecimal.valueOf(centimos, 2).setScale(2).toPlainString();
    }
}
