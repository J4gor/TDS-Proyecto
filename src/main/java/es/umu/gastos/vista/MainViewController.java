package es.umu.gastos.vista;

import es.umu.gastos.Configuracion;
import es.umu.gastos.controlador.ControladorGastos;
import es.umu.gastos.modelo.Categoria;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class MainViewController {

    @FXML private ListView<Categoria> lstCategorias;
    @FXML private TextField txtCategoria;
    @FXML private Button btnCrearCategoria;
    @FXML private Label lblMensaje;

    private ControladorGastos controlador;

    @FXML
    private void initialize() {

        controlador = Configuracion.getInstancia().getControladorGastos();

        btnCrearCategoria.disableProperty().bind(
                txtCategoria.textProperty().isEmpty()
        );

        refrescarCategorias();
    }

    private void refrescarCategorias() {
        lstCategorias.getItems().setAll(controlador.listarCategorias());
    }

    @FXML
    private void crearCategoria() {

        try {
            controlador.crearCategoria(txtCategoria.getText());

            txtCategoria.clear();
            refrescarCategorias();

            lblMensaje.setText("Categoría creada correctamente");

        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        }
    }
}