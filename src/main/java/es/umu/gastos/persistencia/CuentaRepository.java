package es.umu.gastos.persistencia;

import java.util.List;

import es.umu.gastos.modelo.CuentaCompartida;

public interface CuentaRepository {

    void guardar(CuentaCompartida cuenta);

    List<CuentaCompartida> buscarTodas();
}
