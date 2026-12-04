package com.mybakemanager.bakemanager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField urlText;

    @FXML
    private TextField userText;

    @FXML
    private PasswordField passwordText;

    @FXML
    private Button Btningresar;

    @FXML
    public void initialize() {
        urlText.setOnAction(e -> userText.requestFocus());
        userText.setOnAction(e -> passwordText.requestFocus());
        passwordText.setOnAction(e -> ingresar());
    }

    @FXML
    private void ingresar() {
        // Validar que no estén vacíos
        if (urlText.getText().trim().isEmpty()) {
            mostrarAlerta("Por favor, ingrese la URL de la base de datos.", "Campo requerido", Alert.AlertType.WARNING);
            urlText.requestFocus();
            return;
        }
        if (userText.getText().trim().isEmpty()) {
            mostrarAlerta("Por favor, ingrese el nombre de usuario.", "Campo requerido", Alert.AlertType.WARNING);
            userText.requestFocus();
            return;
        }
        if (passwordText.getText().isEmpty()) {
            mostrarAlerta("Por favor, ingrese la contraseña.", "Campo requerido", Alert.AlertType.WARNING);
            passwordText.requestFocus();
            return;
        }

        String url = urlText.getText().trim();
        String usuario = userText.getText().trim();
        String password = passwordText.getText();

        // Probamos conexión usando ManejadorProductosBM
        ManejadorProductosBM db = new ManejadorProductosBM(url, usuario, password);

        if (!db.probarConexion()) {
            mostrarAlerta("No se establece conexión.\nVerifica los datos y la red.", "Error de conexión", Alert.AlertType.ERROR);
            return;
        }

        // Cargar CRUDProductos-view.fxml
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("CRUDProductos-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 800, 480);

            // Pasar los valores de conexión al controlador principal
            CRUDProductosController controller = fxmlLoader.getController();
            controller.configurarConexion(url, usuario, password);

            Stage stage = (Stage) urlText.getScene().getWindow();
            stage.setTitle("BakeManager - Lista de Productos");
            if (getClass().getResourceAsStream("icono.png") != null) {
                stage.getIcons().add(new Image(getClass().getResourceAsStream("icono.png")));
            }
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("No se pudo cargar la ventana de productos: " + e.getMessage(), "Error de interfaz", Alert.AlertType.ERROR);
        }
    }

    private void mostrarAlerta(String mensaje, String titulo, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        Stage stage = null;
        if (urlText != null && urlText.getScene() != null) {
            stage = (Stage) urlText.getScene().getWindow();
        }
        if (stage != null) {
            alerta.initOwner(stage);
        }
        alerta.showAndWait();
    }
}