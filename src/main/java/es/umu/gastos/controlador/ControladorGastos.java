package es.umu.gastos.controlador;

import java.time.LocalDateTime;
import java.util.List;

import es.umu.gastos.modelo.Categoria;
import es.umu.gastos.modelo.Gasto;
import es.umu.gastos.persistencia.CategoriaRepository;
import es.umu.gastos.persistencia.GastoRepository;

public class ControladorGastos {

    private final CategoriaRepository repositorioCategorias;
    private final GastoRepository repositorioGastos;

    public ControladorGastos(CategoriaRepository repositorioCategorias, GastoRepository repositorioGastos) {
        this.repositorioCategorias = repositorioCategorias;
        this.repositorioGastos = repositorioGastos;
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

    public void registrarGasto(long importeCentimos, LocalDateTime fecha, Categoria categoria) {

        Gasto gasto = new Gasto(importeCentimos, fecha, categoria);
        repositorioGastos.guardar(gasto);
    }

    public void modificarGasto(int id, long importeCentimos, LocalDateTime fecha, Categoria categoria) {

        Gasto gasto = new Gasto(id, importeCentimos, fecha, categoria);

        if (!repositorioGastos.actualizar(gasto)) {
            throw new IllegalArgumentException("El gasto no existe");
        }
    }

    public void eliminarGasto(int id) {

        if (!repositorioGastos.eliminar(id)) {
            throw new IllegalArgumentException("El gasto no existe");
        }
    }

    public List<Gasto> listarGastos() {
        return repositorioGastos.buscarTodos();
    }
}