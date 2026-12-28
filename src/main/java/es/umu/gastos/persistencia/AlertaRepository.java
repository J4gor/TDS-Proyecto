package es.umu.gastos.persistencia;

import java.util.List;

import es.umu.gastos.modelo.Alerta;

public interface AlertaRepository {

    Alerta guardar(Alerta alerta);

    boolean eliminar(int id);

    List<Alerta> buscarTodas();
}
