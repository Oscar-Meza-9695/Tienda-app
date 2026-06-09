package com.oscar.tienda.tiendaapp;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MenuController {
    @FXML
    private void abrirVentas(){
        try{
            Stage stage = TiendaApplication.getPrimaryStage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ventas-view.fxml"));
            Scene scene = new Scene(loader.load(), 750, 750);
            stage.setScene(scene);
            stage.setTitle("Tienda Danny - Ventas");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirProductos(){
        try {
            Stage stage = TiendaApplication.getPrimaryStage();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("productos-view.fxml")
            );
            Scene scene = new Scene(loader.load(), 700, 600);
            stage.setScene(scene);
            stage.setTitle("Tienda Danny - Productos");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    @FXML
    private void abrirDeudas(){
        try{
            Stage stage = TiendaApplication.getPrimaryStage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("deudas-view.fxml"));
            Scene scene = new Scene(loader.load(),750, 650);
            stage.setScene(scene);
            stage.setTitle("Tienda Danny - Clientes y Deudas");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    @FXML
    private void abrirReportes(){
        try {
            Stage stage = TiendaApplication.getPrimaryStage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("reportes-view.fxml"));
            Scene scene = new Scene(loader.load(), 860, 700);
            stage.setScene(scene);
            stage.setTitle("Tienda Danny - Reportes");
        } catch (Exception e) {
            System.out.println("Error abriendo reportes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void cerrarSesion(){
        try {
            Stage stage = (Stage) TiendaApplication.getPrimaryStage();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("login-view.fxml")
            );
            Scene scene = new Scene(loader.load(), 350 ,400);
            stage.setScene(scene);
            stage.setTitle("Tieda Danny - Login");
        } catch (Exception e) {
            System.out.println("Error " + e.getMessage());
        }
    }
}
