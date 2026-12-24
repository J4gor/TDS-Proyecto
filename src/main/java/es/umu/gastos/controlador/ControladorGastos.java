package es.umu.gastos.controlador;

import java.util.List;

import es.umu.gastos.modelo.Categoria;
import es.umu.gastos.persistencia.CategoriaRepository;

public class ControladorGastos {

    private final CategoriaRepository repositorioCategorias;

    public ControladorGastos(CategoriaRepository repositorioCategorias) {
        this.repositorioCategorias = repositorioCategorias;
    }

    public void crearCategoria(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (existeCategoria(nombre.strip())) {
            throw new IllegalArgumentException("La categoría ya existe");
        }

        Categoria categoria = new Categoria(nombre.strip());
        repositorioCategorias.guardar(categoria);
    }

    public boolean existeCategoria(String nombre) {
        return listarCategorias().stream()
                .anyMatch(c -> c.getNombre().equalsIgnoreCase(nombre));
    }

    public List<Categoria> listarCategorias() {
        return repositorioCategorias.buscarTodas();
    }
}