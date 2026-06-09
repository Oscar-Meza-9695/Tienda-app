package com.oscar.tienda.tiendaapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class TiendaApplication extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        FXMLLoader fxmlLoader = new FXMLLoader(TiendaApplication.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 350, 400);
        stage.setScene(scene);
        stage.setTitle("Tienda Danny - Login");
        stage.setResizable(false);
        stage.show();
    }

    //Metodo statico para obtener el stage desde cualquier controller
    public static Stage getPrimaryStage(){
        return primaryStage;
    }
    public static void main(String[] args){
        launch();
    }
}
