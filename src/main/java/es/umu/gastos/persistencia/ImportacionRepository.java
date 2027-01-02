package es.umu.gastos.persistencia;

import java.util.List;

import es.umu.gastos.importacion.Movimiento;

public interface ImportacionRepository {

    void guardar(List<Movimiento> movimientos);

}