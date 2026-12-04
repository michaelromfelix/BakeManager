package com.mybakemanager.bakemanager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class CRUDProductosController {

    @FXML
    private TextField idText;
    @FXML
    private TextField nombreText;
    @FXML
    private TextField precioText;
    @FXML
    private TextField categoriaText;
    @FXML
    private TextField existenciaText;

    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnLimpiar;
    @FXML
    private Button btnBuscar;

    @FXML
    private TableView<Producto> tablaProductos;
    @FXML
    private TableColumn<Producto, Integer> columnaId;
    @FXML
    private TableColumn<Producto, String> columnaNombre;
    @FXML
    private TableColumn<Producto, Double> columnaPrecio;
    @FXML
    private TableColumn<Producto, String> columnaCategoria;
    @FXML
    private TableColumn<Producto, Integer> columnaExistencias;

    private ManejadorProductosBM productosDB;
    private ObservableList<Producto> listaProductos;

    public void configurarConexion(String url, String usuario, String password) {
        productosDB = new ManejadorProductosBM(url, usuario, password);
        cargarDatos();
    }

    @FXML
    public void initialize() {
        columnaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        columnaCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        columnaExistencias.setCellValueFactory(new PropertyValueFactory<>("existencias"));

        tablaProductos.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> cargarSeleccionado()
        );

        nombreText.setOnAction(e -> precioText.requestFocus());
        precioText.setOnAction(e -> categoriaText.requestFocus());
        categoriaText.setOnAction(e -> existenciaText.requestFocus());
        existenciaText.setOnAction(e -> guardar());
    }

    private void cargarSeleccionado() {
        Producto producto = tablaProductos.getSelectionModel().getSelectedItem();
        if (producto != null) {
            idText.setText(String.valueOf(producto.getId()));
            nombreText.setText(producto.getNombre());
            precioText.setText(String.valueOf(producto.getPrecio()));
            categoriaText.setText(producto.getCategoria());
            existenciaText.setText(String.valueOf(producto.getExistencias()));
        }
    }

    @FXML
    private void guardar() {
        try {
            String idTexto = idText.getText().trim();
            String nombre = nombreText.getText().trim();
            String precioTexto = precioText.getText().trim();
            String categoria = categoriaText.getText().trim();
            String existenciaTexto = existenciaText.getText().trim();

            if (nombre.isEmpty()) {
                mostrarAlerta("Debe ingresar un nombre", "Error", Alert.AlertType.ERROR);
                nombreText.requestFocus();
                return;
            }
            if (categoria.isEmpty()) {
                mostrarAlerta("Debe ingresar una categoría", "Error", Alert.AlertType.ERROR);
                categoriaText.requestFocus();
                return;
            }
            if (precioTexto.isEmpty()) {
                mostrarAlerta("Debe ingresar un precio", "Error", Alert.AlertType.ERROR);
                precioText.requestFocus();
                return;
            }
            if (existenciaTexto.isEmpty()) {
                mostrarAlerta("Debe ingresar las existencias", "Error", Alert.AlertType.ERROR);
                existenciaText.requestFocus();
                return;
            }

            double precio = Double.parseDouble(precioTexto);
            int existencias = Integer.parseInt(existenciaTexto);
            int id = idTexto.isEmpty() ? 0 : Integer.parseInt(idTexto);

            Producto producto = new Producto(id, nombre, precio, categoria, existencias);

            int resultado;
            if (id == 0) {
                resultado = productosDB.insertarPS(producto);
            } else {
                resultado = productosDB.actualizarPS(producto);
            }

            if (resultado > 0) {
                cargarDatos();
                mostrarAlerta("Producto guardado correctamente", "Operación exitosa", Alert.AlertType.INFORMATION);
            } else {
                mostrarAlerta("Producto no encontrado", "Operación fallida", Alert.AlertType.WARNING);
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("El precio debe ser numérico y las existencias un número entero", "Dato no válido", Alert.AlertType.WARNING);
        } catch (IllegalArgumentException e) {
            mostrarAlerta(e.getMessage(), "Dato no válido", Alert.AlertType.WARNING);
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error en la base de datos: " + e.getMessage(), "Error", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void eliminar() {
        try {
            String idTexto = idText.getText().trim();
            if (idTexto.isEmpty()) {
                mostrarAlerta("Selecciona un producto de la tabla o ingresa un ID para eliminar", "Dato requerido", Alert.AlertType.WARNING);
                return;
            }

            int id = Integer.parseInt(idTexto);
            if (confirmar("¿Está seguro de eliminar el producto con ID " + id + "?", "Confirmar eliminación")) {
                int resultado = productosDB.eliminarPS(id);
                cargarDatos();
                if (resultado > 0) {
                    mostrarAlerta("Producto eliminado correctamente", "Operación exitosa", Alert.AlertType.INFORMATION);
                } else {
                    mostrarAlerta("No se encontró un producto con ese ID", "Operación fallida", Alert.AlertType.WARNING);
                }
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("El ID debe ser un número entero válido", "Dato no válido", Alert.AlertType.WARNING);
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error en la base de datos: " + e.getMessage(), "Error", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void limpiar() {
        idText.clear();
        nombreText.clear();
        precioText.clear();
        categoriaText.clear();
        existenciaText.clear();
        tablaProductos.getSelectionModel().clearSelection();
        nombreText.requestFocus();
    }

    @FXML
    private void cargarDatos() {
        try {
            listaProductos = FXCollections.observableArrayList(productosDB.getProductosPS());
            tablaProductos.setItems(listaProductos);
            limpiar();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("No se pudieron cargar los productos desde la base de datos", "Error al cargar productos", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void buscar() {
        try {
            String nombre = nombreText.getText().trim();
            String categoria = categoriaText.getText().trim();
            String precioTexto = precioText.getText().trim();
            String existenciaTexto = existenciaText.getText().trim();

            double precio = 0;
            if (!precioTexto.isEmpty()) {
                precio = Double.parseDouble(precioTexto);
                if (precio < 0) {
                    mostrarAlerta("El precio no puede ser negativo", "Dato no válido", Alert.AlertType.WARNING);
                    return;
                }
            }

            int existencias = -1;
            if (!existenciaTexto.isEmpty()) {
                existencias = Integer.parseInt(existenciaTexto);
                if (existencias < 0) {
                    mostrarAlerta("Las existencias no pueden ser negativas", "Dato no válido", Alert.AlertType.WARNING);
                    return;
                }
            }

            listaProductos = FXCollections.observableArrayList(
                    productosDB.getProductosPorFiltroCS(nombre, categoria, precio, existencias)
            );
            tablaProductos.setItems(listaProductos);
        } catch (NumberFormatException e) {
            mostrarAlerta("Introduce un precio o existencias válidos para buscar", "Dato no válido", Alert.AlertType.WARNING);
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("No se pudieron buscar los productos desde la base de datos", "Error al buscar productos", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void ventas() {
        abrirVentanaMovimiento("Ventas-view.fxml", "BakeManager - Ventas", true);
    }

    @FXML
    private void entradas() {
        abrirVentanaMovimiento("Entradas-view.fxml", "BakeManager - Entradas", false);
    }

    private void abrirVentanaMovimiento(String fxmlName, String titulo, boolean esVenta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlName));
            Parent root = loader.load();

            if (esVenta) {
                VentasController controller = loader.getController();
                controller.configurarConexion(productosDB.getUrl(), productosDB.getUser(), productosDB.getPassword());
            } else {
                EntradasController controller = loader.getController();
                controller.configurarConexion(productosDB.getUrl(), productosDB.getUser(), productosDB.getPassword());
            }

            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarDatos(); // Refresca existencias en la tabla de productos al volver
        } catch (IOException e) {
            mostrarAlerta("Error al abrir ventana",
                    "No se pudo cargar " + fxmlName + ": " + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void mostrarAlerta(String mensaje, String titulo, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        Stage stage = null;
        if (tablaProductos != null && tablaProductos.getScene() != null) {
            stage = (Stage) tablaProductos.getScene().getWindow();
        }
        if (stage != null) {
            alerta.initOwner(stage);
        }
        alerta.showAndWait();
    }

    private boolean confirmar(String mensaje, String titulo) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        Stage stage = null;
        if (tablaProductos != null && tablaProductos.getScene() != null) {
            stage = (Stage) tablaProductos.getScene().getWindow();
        }
        if (stage != null) {
            alerta.initOwner(stage);
        }
        Optional<ButtonType> resultado = alerta.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }
}