package es.umu.gastos.persistencia;

import java.util.List;

import es.umu.gastos.modelo.Gasto;

public interface GastoRepository {

    boolean guardar(Gasto gasto);

    boolean actualizar(Gasto gasto);

    boolean eliminar(int id);

    List<Gasto> buscarTodos();
}