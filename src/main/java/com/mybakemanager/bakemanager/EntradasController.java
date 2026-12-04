package com.mybakemanager.bakemanager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.List;

public class EntradasController {

    @FXML
    private ComboBox<Producto> comboProductoEntrada;

    @FXML
    private Label lblExistenciasActuales;

    @FXML
    private TextField txtCantidadEntrada;

    @FXML
    private ComboBox<String> comboOrigenEntrada;

    @FXML
    private Button btnRegistrarEntrada;

    @FXML
    private Button btnLimpiarEntrada;

    @FXML
    private Button btnVolverEntrada;

    private ManejadorMovimientosBM manejador;
    private final ObservableList<Producto> productosObservable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarComboProductos();
        configurarComboOrigen();
        configurarFiltroEnteroEstricto(txtCantidadEntrada);

        comboProductoEntrada.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            actualizarExistenciasActuales();
        });
    }

    public void configurarConexion(String url, String usuario, String password) {
        this.manejador = new ManejadorMovimientosBM(url, usuario, password);
        cargarProductos();
    }

    private void configurarComboProductos() {
        comboProductoEntrada.setItems(productosObservable);
        comboProductoEntrada.setConverter(new StringConverter<>() {
            @Override
            public String toString(Producto p) {
                if (p == null) {
                    return "";
                }
                return p.getNombre() + " (ID: " + p.getId() + ")";
            }

            @Override
            public Producto fromString(String string) {
                return null;
            }
        });
    }

    private void configurarComboOrigen() {
        comboOrigenEntrada.setItems(FXCollections.observableArrayList(
                "Horno propio",
                "Proveedor",
                "Reabastecimiento interno"
        ));
        comboOrigenEntrada.getSelectionModel().selectFirst();
    }

    private void configurarFiltroEnteroEstricto(TextField campo) {
        campo.setTextFormatter(new TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();
            if (nuevoTexto.isEmpty() || nuevoTexto.matches("\\d+")) {
                return change;
            }
            return null;
        }));
    }

    private void cargarProductos() {
        if (manejador == null) {
            return;
        }
        try {
            List<Producto> lista = manejador.listarProductos();
            productosObservable.setAll(lista);
            if (!productosObservable.isEmpty()) {
                comboProductoEntrada.getSelectionModel().selectFirst();
            } else {
                lblExistenciasActuales.setText("0");
            }
            actualizarExistenciasActuales();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudieron cargar los productos: " + e.getMessage());
        }
    }

    private void actualizarExistenciasActuales() {
        Producto seleccionado = comboProductoEntrada.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblExistenciasActuales.setText("0");
            return;
        }
        lblExistenciasActuales.setText(String.valueOf(seleccionado.getExistencias()));
    }

    @FXML
    private void registrarEntrada() {
        if (manejador == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin conexión", "No se ha configurado la conexión a la base de datos.");
            return;
        }

        Producto seleccionado = comboProductoEntrada.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Producto requerido", "Selecciona un producto para registrar la entrada.");
            return;
        }

        String textoCantidad = txtCantidadEntrada.getText().trim();
        if (textoCantidad.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad requerida", "Ingresa un número entero mayor a 0.");
            return;
        }

        final int cantidad;
        try {
            cantidad = Integer.parseInt(textoCantidad);
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Solo enteros", "La cantidad debe ser un valor entero (int) válido.");
            return;
        }

        if (cantidad <= 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida", "La cantidad a sumar debe ser mayor a 0.");
            return;
        }

        String origen = comboOrigenEntrada.getEditor().getText();
        if (origen == null || origen.isBlank()) {
            origen = comboOrigenEntrada.getSelectionModel().getSelectedItem();
        }

        try {
            manejador.registrarEntrada(seleccionado.getId(), cantidad, origen);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Entrada registrada",
                    "Se sumaron " + cantidad + " unidad(es) a " + seleccionado.getNombre() + ".");
            limpiar();
            cargarProductos();
        } catch (SQLException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar entrada", e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        txtCantidadEntrada.clear();
        comboOrigenEntrada.getSelectionModel().selectFirst();
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) btnVolverEntrada.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}