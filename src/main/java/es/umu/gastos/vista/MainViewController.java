package es.umu.gastos.vista;

import java.time.LocalDate;
import java.time.LocalDateTime;

import es.umu.gastos.Configuracion;
import es.umu.gastos.controlador.ControladorGastos;
import es.umu.gastos.modelo.Categoria;
import es.umu.gastos.modelo.Gasto;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class MainViewController {

    @FXML private ListView<Categoria> lstCategorias;
    @FXML private TextField txtCategoria;
    @FXML private Button btnCrearCategoria;
    @FXML private Label lblMensaje;

    @FXML private TableView<Gasto> tablaGastos;
    @FXML private TableColumn<Gasto, Integer> colId;
    @FXML private TableColumn<Gasto, Double> colImporte;
    @FXML private TableColumn<Gasto, LocalDate> colFecha;
    @FXML private TableColumn<Gasto, Categoria> colCategoria;

    @FXML private TextField txtImporte;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private Button btnModificar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensajeGasto;

    private ControladorGastos controlador;

    @FXML
    private void initialize() {

        controlador = Configuracion.getInstancia().getControladorGastos();

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colImporte.setCellValueFactory(new PropertyValueFactory<>("importe"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaGasto"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));

        btnCrearCategoria.disableProperty().bind(txtCategoria.textProperty().isEmpty());

        btnModificar.disableProperty().bind(
                tablaGastos.getSelectionModel().selectedItemProperty().isNull());

        btnEliminar.disableProperty().bind(
                tablaGastos.getSelectionModel().selectedItemProperty().isNull());

        tablaGastos.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionado) -> mostrarGasto(seleccionado));

        dpFecha.setValue(LocalDate.now());

        refrescarCategorias();
        refrescarGastos();
    }

    private void refrescarCategorias() {

        lstCategorias.getItems().setAll(controlador.listarCategorias());
        cmbCategoria.getItems().setAll(lstCategorias.getItems());
    }

    private void refrescarGastos() {
        tablaGastos.getItems().setAll(controlador.listarGastos());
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

    private void mostrarGasto(Gasto gasto) {

        if (gasto != null) {

            txtImporte.setText(String.valueOf(gasto.getImporte()));
            dpFecha.setValue(gasto.getFechaGasto());

            for (Categoria categoria : cmbCategoria.getItems()) {

                if (categoria.getId() == gasto.getCategoria().getId()) {
                    cmbCategoria.setValue(categoria);
                    break;
                }
            }
        }
    }

    private long leerImporte() {

        String texto = txtImporte.getText().replace(',', '.');

        if (!texto.matches("[0-9]{1,12}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("Importe incorrecto");
        }

        double importe = Double.parseDouble(texto);

        return Math.round(importe * 100);
    }

    private LocalDateTime leerFecha() {

        if (dpFecha.getValue() == null) {
            throw new IllegalArgumentException("Seleccione una fecha");
        }

        return dpFecha.getValue().atStartOfDay();
    }

    @FXML
    private void registrarGasto() {

        try {
            long importe = leerImporte();
            LocalDateTime fecha = leerFecha();
            Categoria categoria = cmbCategoria.getValue();

            controlador.registrarGasto(importe, fecha, categoria);

            refrescarGastos();
            limpiarFormulario();

            lblMensajeGasto.setText("Gasto registrado correctamente");

        } catch (IllegalArgumentException e) {
            lblMensajeGasto.setText(e.getMessage());
        }
    }

    @FXML
    private void modificarGasto() {

        Gasto gasto = tablaGastos.getSelectionModel().getSelectedItem();

        if (gasto != null) {

            try {
                long importe = leerImporte();
                LocalDateTime fecha = leerFecha();
                Categoria categoria = cmbCategoria.getValue();

                controlador.modificarGasto(gasto.getId(), importe, fecha, categoria);

                refrescarGastos();
                limpiarFormulario();

                lblMensajeGasto.setText("Gasto modificado correctamente");

            } catch (IllegalArgumentException e) {
                lblMensajeGasto.setText(e.getMessage());
            }
        }
    }

    @FXML
    private void eliminarGasto() {

        Gasto gasto = tablaGastos.getSelectionModel().getSelectedItem();

        if (gasto != null) {

            try {
                controlador.eliminarGasto(gasto.getId());

                refrescarGastos();
                limpiarFormulario();

                lblMensajeGasto.setText("Gasto eliminado correctamente");

            } catch (IllegalArgumentException e) {
                lblMensajeGasto.setText(e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarFormulario() {

        txtImporte.clear();
        dpFecha.setValue(LocalDate.now());
        cmbCategoria.getSelectionModel().clearSelection();
        tablaGastos.getSelectionModel().clearSelection();
        lblMensajeGasto.setText("");
    }
}