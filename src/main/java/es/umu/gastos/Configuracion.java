package es.umu.gastos;

import es.umu.gastos.controlador.ControladorGastos;

import es.umu.gastos.persistencia.CuentaRepository;
import es.umu.gastos.persistencia.CuentaRepositorySQLite;
import es.umu.gastos.controlador.ServicioAlertas;
import es.umu.gastos.persistencia.AlertaRepository;
import es.umu.gastos.persistencia.AlertaRepositorySQLite;
import es.umu.gastos.persistencia.BaseDatosSQLite;
import es.umu.gastos.persistencia.CategoriaRepository;
import es.umu.gastos.persistencia.CategoriaRepositorySQLite;
import es.umu.gastos.persistencia.GastoRepository;
import es.umu.gastos.persistencia.GastoRepositorySQLite;
import es.umu.gastos.persistencia.NotificacionRepository;
import es.umu.gastos.persistencia.NotificacionRepositorySQLite;
import es.umu.gastos.persistencia.TablasAlertasSQLite;
import es.umu.gastos.persistencia.ImportacionRepository;
import es.umu.gastos.persistencia.ImportacionSQLite;


public class Configuracion {

    private static Configuracion instancia;

    private final ControladorGastos controladorGastos;
    private final AlertaRepository repositorioAlertas;
    private final NotificacionRepository repositorioNotificaciones;
    private final ServicioAlertas servicioAlertas;

    private Configuracion() {

        BaseDatosSQLite baseDatos = new BaseDatosSQLite("gastos.db");

        new TablasAlertasSQLite(baseDatos);

        CategoriaRepository repositorioCategorias = new CategoriaRepositorySQLite(baseDatos);
        GastoRepository repositorioGastos = new GastoRepositorySQLite(baseDatos);
        CuentaRepository repositorioCuentas = new CuentaRepositorySQLite(baseDatos);
        ImportacionRepository importaciones = new ImportacionSQLite(baseDatos);

        repositorioAlertas = new AlertaRepositorySQLite(baseDatos);
        repositorioNotificaciones = new NotificacionRepositorySQLite(baseDatos);

        servicioAlertas = new ServicioAlertas(repositorioAlertas, repositorioNotificaciones);

        controladorGastos = new ControladorGastos(repositorioCategorias, repositorioGastos, repositorioCuentas, servicioAlertas, importaciones);

        inicializarCategorias();
    }
    

    public static Configuracion getInstancia() {
        if (instancia == null) {
            instancia = new Configuracion();
        }
        return instancia;
    }

    public ControladorGastos getControladorGastos() {
        return controladorGastos;
    }

    public AlertaRepository getRepositorioAlertas() {
        return repositorioAlertas;
    }

    public NotificacionRepository getRepositorioNotificaciones() {
        return repositorioNotificaciones;
    }

    public ServicioAlertas getServicioAlertas() {
        return servicioAlertas;
    }

    private void inicializarCategorias() {

        if (!controladorGastos.existeCategoria("Alimentación")) {
            controladorGastos.crearCategoria("Alimentación");
        }

        if (!controladorGastos.existeCategoria("Transporte")) {
            controladorGastos.crearCategoria("Transporte");
        }

        if (!controladorGastos.existeCategoria("Entretenimiento")) {
            controladorGastos.crearCategoria("Entretenimiento");
        }
    }
}
