package com.mybakemanager.bakemanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;

import java.io.IOException;

public class CRUDProductosApp extends Application {

    public static void main(String[] args) {
        Application.launch(args);
    } //Fin del main

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(CRUDProductosApp.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 450, 240);
        stage.setTitle("BakeManager");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icono.png")));
        stage.setScene(scene);
        stage.show();
    }


}//Fin de la clase
