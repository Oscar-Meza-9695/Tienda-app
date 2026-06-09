package com.oscar.tienda.tiendaapp;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML
    private TextField usuarioField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label mensajeError;

    @FXML
    private void handleLogin(){
        String usuario = usuarioField.getText();
        String contraseña = passwordField.getText();

        //Validacion para que ambos campos tengan contenido
        if(usuario.isEmpty() || contraseña.isEmpty()){
            mensajeError.setText("Por favor rellene los dos campos");
            return;
        }

        mensajeError.setStyle("-fx-text-fill: blue;");
        mensajeError.setText("Conectando");

        //Lamar a la API
        boolean exito = ApiService.login(usuario,contraseña);

        if(exito){
            mensajeError.setStyle("-fx-text-fill: green");
            mensajeError.setText("Login exitoso");
            //Se abre el menu principal
            abrirMenuPrincipal();
        }else {
            mensajeError.setStyle("-fx-text-fill: red");
            mensajeError.setText("Usuario o contraseña incorrectos");
        }
    }

    private void abrirMenuPrincipal(){
        try {
            Stage stage = TiendaApplication.getPrimaryStage();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("menu-view.fxml")
            );
            Scene scene = new Scene(loader.load(), 400, 500);
            stage.setScene(scene);
            stage.setTitle("Tienda Danny - Menu Principal");
        } catch (Exception e) {
            mensajeError.setText("Error abriendo el menu: " + e.getMessage());
        }
    }
}
