package es.umu.gastos.persistencia;

import java.time.LocalDateTime;
import java.util.List;

import es.umu.gastos.modelo.Notificacion;

public interface NotificacionRepository {

    boolean guardar(Notificacion notificacion);

    boolean existeParaPeriodo(int alertaId, LocalDateTime periodoInicio);

    List<Notificacion> buscarTodas();
}
