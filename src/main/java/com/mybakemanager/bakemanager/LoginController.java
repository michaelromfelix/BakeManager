package com.mybakemanager.bakemanager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Statement;

public class LoginController {

    @FXML
    private TextField urlText;

    @FXML
    private TextField userText;

    @FXML
    private PasswordField passwordText;

    @FXML
    private void ingresar() {
        //Validar que no esten vacios//
        if (urlText.getText().trim().isEmpty()) {
            mostrarAlerta("Campo requerido", "Por favor, ingrese la URL de la base de datos.", Alert.AlertType.WARNING);
            urlText.requestFocus(); // Pone el cursor automáticamente en la caja de URL
            return;
        }
        if (userText.getText().trim().isEmpty()) {
            mostrarAlerta("Campo requerido", "Por favor, ingrese el nombre de usuario.", Alert.AlertType.WARNING);
            userText.requestFocus();
            return;
        }

        if (passwordText.getText().isEmpty()) {
            mostrarAlerta("Campo requerido", "Por favor, ingrese la contraseña.", Alert.AlertType.WARNING);
            passwordText.requestFocus();
            return;
        }

        String url = urlText.getText();
        String usuario = userText.getText();
        String password = passwordText.getText();

        //BASE EN LA NUBE DE PRUEBA//
        //String url = "jdbc:mysql://uv39mrqwal49z0jv:Q9r7MQMNrDkEBpuMmFc8@bm5mmfguc9ywtyw61mex-mysql.services.clever-cloud.com:3306/bm5mmfguc9ywtyw61mex";  String usuario = "uv39mrqwal49z0jv";  String password = "Q9r7MQMNrDkEBpuMmFc8";

        //Probamos conexion
        ManejadorProductosBM db = new ManejadorProductosBM(url, usuario, password);

        if (!db.probarConexion()) {//no da conexion
            mostrarAlerta("No se establece conexion \nVerifica los datos y la red", "Error de conexion", Alert.AlertType.ERROR);
            return;
        }

        //Cargar CRUDEmpleados-view
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("CRUDEmpleados-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 600, 600);
            //pasar los valores al controller
            CRUDProductosController controller = fxmlLoader.getController();
            controller.configurarConexion(url, usuario, password);

            Stage stage = (Stage) welcomeText.getScene().getWindow();
            stage.setTitle("Aplicacion CRUD Empleados JavaFX - by Romero Felix");
            stage.getIcons().add(new Image(getClass().getResourceAsStream("icono.png")));
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private void mostrarAlerta(String mensaje, String titulo, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        //Obtener la ventana principal
        Stage stage = null;
        if (welcomeText.getScene() != null) {
            stage = (Stage) welcomeText.getScene().getWindow();
        }

        if (stage != null) {
            alerta.initOwner(stage); //Establece la ventana principal como propietaria de la alerta
        }
        alerta.showAndWait();
    }

}
