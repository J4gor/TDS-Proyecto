package es.umu.gastos;

import es.umu.gastos.controlador.ControladorGastos;
import es.umu.gastos.persistencia.BaseDatosSQLite;
import es.umu.gastos.persistencia.CategoriaRepository;
import es.umu.gastos.persistencia.CategoriaRepositorySQLite;

public class Configuracion {

    private static Configuracion instancia;

    private final ControladorGastos controladorGastos;

    private Configuracion() {

        BaseDatosSQLite baseDatos = new BaseDatosSQLite("gastos.db");

        CategoriaRepository repositorioCategorias = new CategoriaRepositorySQLite(baseDatos);

        controladorGastos = new ControladorGastos(repositorioCategorias);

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