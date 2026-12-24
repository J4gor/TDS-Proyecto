package es.umu.gastos.persistencia;

import java.util.List;

import es.umu.gastos.modelo.Categoria;

public interface CategoriaRepository {
    boolean guardar(Categoria categoria);
    List<Categoria> buscarTodas();
}
