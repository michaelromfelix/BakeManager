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

public class VentasController {

    @FXML
    private ComboBox<Producto> comboProductoVenta;

    @FXML
    private Label lblStockDisponible;

    @FXML
    private TextField txtCantidadVenta;

    @FXML
    private TextField txtClienteNota;

    @FXML
    private Label lblTotalVenta;

    @FXML
    private Button btnRegistrarVenta;

    @FXML
    private Button btnLimpiarVenta;

    @FXML
    private Button btnVolverVenta;

    private ManejadorMovimientosBM manejador;
    private final ObservableList<Producto> productosObservable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarComboProductos();
        configurarFiltroEntero(txtCantidadVenta);

        comboProductoVenta.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            actualizarStockYTotal();
        });

        txtCantidadVenta.textProperty().addListener((obs, oldVal, newVal) -> {
            actualizarTotalEstimado();
        });
    }

    public void configurarConexion(String url, String usuario, String password) {
        this.manejador = new ManejadorMovimientosBM(url, usuario, password);
        cargarProductos();
    }

    private void configurarComboProductos() {
        comboProductoVenta.setItems(productosObservable);
        comboProductoVenta.setConverter(new StringConverter<>() {
            @Override
            public String toString(Producto p) {
                if (p == null) {
                    return "";
                }
                return p.getNombre() + " ($" + String.format("%.2f", p.getPrecio()) + ")";
            }

            @Override
            public Producto fromString(String string) {
                return null;
            }
        });
    }

    private void configurarFiltroEntero(TextField campo) {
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
                comboProductoVenta.getSelectionModel().selectFirst();
            } else {
                lblStockDisponible.setText("0");
                lblTotalVenta.setText("$0.00");
            }
            actualizarStockYTotal();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudieron cargar los productos: " + e.getMessage());
        }
    }

    private void actualizarStockYTotal() {
        Producto seleccionado = comboProductoVenta.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblStockDisponible.setText("0");
            lblTotalVenta.setText("$0.00");
            return;
        }
        lblStockDisponible.setText(String.valueOf(seleccionado.getExistencias()));
        actualizarTotalEstimado();
    }

    private void actualizarTotalEstimado() {
        Producto seleccionado = comboProductoVenta.getSelectionModel().getSelectedItem();
        String textoCantidad = txtCantidadVenta.getText().trim();

        if (seleccionado == null || textoCantidad.isEmpty()) {
            lblTotalVenta.setText("$0.00");
            return;
        }

        try {
            int cantidad = Integer.parseInt(textoCantidad);
            if (cantidad <= 0) {
                lblTotalVenta.setText("$0.00");
                return;
            }
            double total = seleccionado.getPrecio() * cantidad;
            lblTotalVenta.setText("$" + String.format("%.2f", total));
        } catch (NumberFormatException e) {
            lblTotalVenta.setText("$0.00");
        }
    }

    @FXML
    private void registrarVenta() {
        if (manejador == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin conexión", "No se ha configurado la conexión a la base de datos.");
            return;
        }

        Producto seleccionado = comboProductoVenta.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Producto requerido", "Selecciona un producto para registrar la venta.");
            return;
        }

        String textoCantidad = txtCantidadVenta.getText().trim();
        if (textoCantidad.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad requerida", "Ingresa una cantidad entera mayor a 0.");
            return;
        }

        final int cantidad;
        try {
            cantidad = Integer.parseInt(textoCantidad);
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida", "La cantidad debe ser un número entero válido.");
            return;
        }

        if (cantidad <= 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida", "La cantidad debe ser mayor a 0.");
            return;
        }

        if (cantidad > seleccionado.getExistencias()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente",
                    "Solo hay " + seleccionado.getExistencias() + " existencias disponibles de " + seleccionado.getNombre() + ".");
            return;
        }

        String nota = txtClienteNota.getText();

        try {
            manejador.registrarVenta(seleccionado.getId(), cantidad, nota);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Venta registrada",
                    "Se registró la venta de " + cantidad + " unidad(es) de " + seleccionado.getNombre() + ".");
            limpiar();
            cargarProductos();
        } catch (SQLException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar venta", e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        txtCantidadVenta.clear();
        txtClienteNota.clear();
        lblTotalVenta.setText("$0.00");
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) btnVolverVenta.getScene().getWindow();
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