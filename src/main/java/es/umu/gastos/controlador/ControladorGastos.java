package es.umu.gastos.controlador;

import java.time.LocalDateTime;
import java.util.List;

import es.umu.gastos.modelo.Categoria;
import es.umu.gastos.modelo.CuentaCompartida;
import es.umu.gastos.modelo.Gasto;
import es.umu.gastos.modelo.GastoCompartido;
import es.umu.gastos.modelo.Participante;
import es.umu.gastos.persistencia.CategoriaRepository;
import es.umu.gastos.persistencia.CuentaRepository;
import es.umu.gastos.persistencia.GastoRepository;
import es.umu.gastos.importacion.Movimiento;
import es.umu.gastos.persistencia.ImportacionRepository;
import java.time.LocalDate;
import java.time.Month;

public class ControladorGastos {

    private final CategoriaRepository repositorioCategorias;
    private final GastoRepository repositorioGastos;
    private final CuentaRepository repositorioCuentas;
    private final ServicioAlertas servicioAlertas;
    private final ImportacionRepository importaciones;

    public ControladorGastos(CategoriaRepository repositorioCategorias, GastoRepository repositorioGastos, CuentaRepository repositorioCuentas, ServicioAlertas servicioAlertas, ImportacionRepository importaciones) {
        this.repositorioCategorias = repositorioCategorias;
        this.repositorioGastos = repositorioGastos;
        this.repositorioCuentas = repositorioCuentas;
        this.servicioAlertas = servicioAlertas;
        this.importaciones = importaciones;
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
        
        servicioAlertas.comprobarAlertas(listarGastos(), fecha);
    }

    public void modificarGasto(int id, long importeCentimos, LocalDateTime fecha, Categoria categoria) {

        Gasto gasto = new Gasto(id, importeCentimos, fecha, categoria);

        if (!repositorioGastos.actualizar(gasto)) {
            throw new IllegalArgumentException("El gasto no existe");
        }
        
        servicioAlertas.comprobarAlertas(listarGastos(), fecha);
        
    }

    public void eliminarGasto(int id) {

        if (!repositorioGastos.eliminar(id)) {
            throw new IllegalArgumentException("El gasto no existe");
        }
    }

    public List<Gasto> listarGastos() {
        return repositorioGastos.buscarTodos();
    }

    public void crearCuenta(String nombre, List<String> nombres, List<Integer> porcentajes) {

        String clave = nombre.strip();

        if (clave.equalsIgnoreCase("Personal") || repositorioCuentas.buscarTodas().stream()
                .anyMatch(c -> c.getNombre().equalsIgnoreCase(clave))) {

            throw new IllegalArgumentException("Ese nombre de cuenta ya está en uso");
        }

        List<String> miembros = nombres.stream()
                .map(String::strip)
                .toList();

        CuentaCompartida cuenta;

        if (porcentajes.isEmpty()) {
            cuenta = new CuentaCompartida(clave, miembros);
        } else {
            cuenta = new CuentaCompartida(clave, miembros, porcentajes);
        }

        repositorioCuentas.guardar(cuenta);
    }

    public List<CuentaCompartida> listarCuentas() {

        List<CuentaCompartida> cuentas = repositorioCuentas.buscarTodas();

        for (Gasto gasto : listarGastos()) {

            if (gasto instanceof GastoCompartido) {

                GastoCompartido compartido = (GastoCompartido) gasto;

                for (CuentaCompartida cuenta : cuentas) {

                    if (cuenta.getNombre().equals(compartido.getCuenta())) {
                        cuenta.recuperarGasto(compartido);
                        break;
                    }
                }
            }
        }

        return cuentas;
    }

    public void registrarCompartido(long importe, LocalDateTime fecha, Categoria categoria, CuentaCompartida cuenta, Participante pagador) {

        if (cuenta == null || pagador == null) {
            throw new IllegalArgumentException("Seleccione una cuenta y un pagador");
        }

        boolean pertenece = cuenta.getParticipantes().stream()
                .anyMatch(p -> p.getId() == pagador.getId());

        if (!pertenece) {
            throw new IllegalArgumentException("El pagador no pertenece a la cuenta");
        }

        GastoCompartido gasto = new GastoCompartido(importe, fecha, categoria, pagador);

        repositorioGastos.guardar(gasto);
        
        servicioAlertas.comprobarAlertas(listarGastos(), fecha);
    }
    
    public void importar(List<Movimiento> movimientos) {

        importaciones.guardar(movimientos);

        List<Gasto> gastos = listarGastos();

        movimientos.stream()
                .map(m -> m.fecha().toLocalDate())
                .distinct()
                .sorted()
                .forEach(d -> servicioAlertas.comprobarAlertas(gastos, d.atStartOfDay()));
    }
    
    public List<Gasto> filtrarGastos(List<Month> meses, LocalDate inicio, LocalDate fin, List<Categoria> categorias) {

        if (inicio != null && fin != null && inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final");
        }

        List<Integer> ids = categorias.stream()
                .map(Categoria::getId)
                .toList();

        return listarGastos().stream()
                .filter(g -> meses.isEmpty() || meses.contains(g.getFechaGasto().getMonth()))
                .filter(g -> inicio == null || !g.getFechaGasto().isBefore(inicio))
                .filter(g -> fin == null || !g.getFechaGasto().isAfter(fin))
                .filter(g -> ids.isEmpty() || ids.contains(g.getCategoria().getId()))
                .toList();
    }
    
    
}