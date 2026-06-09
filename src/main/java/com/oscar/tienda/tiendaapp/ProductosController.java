package com.oscar.tienda.tiendaapp;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.lang.reflect.Type;
import java.util.List;

public class ProductosController {
    @FXML private TextField nombreField;
    @FXML private TextField descripcionField;
    @FXML private TextField precioField;
    @FXML private TextField codigoBarrasField;
    @FXML private TextField buscarField;
    @FXML private Label mensajeProducto;
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, Long> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colDescripcion;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, String> colCodigo;

    @FXML
    public void initialize(){
        //Configuracion de las columnas
        colId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoBarras"));

        //Cragar los productos al abrir la pantalla
        cargarProductos();
    }

    @FXML
    public void cargarProductos(){
        String respuesta = ApiService.get("/productos");
        if(respuesta != null){
            List<Producto> productos = parsearProductos(respuesta);
            ObservableList<Producto> lista = FXCollections.observableArrayList(productos);
            tablaProductos.setItems(lista);
        }
    }

    @FXML
    private void guardarProducto(){
        String nombre = nombreField.getText();
        String descripcion = descripcionField.getText();
        String precio = precioField.getText();
        String codigo = codigoBarrasField.getText();

        if(nombre.isEmpty() || descripcion.isEmpty() || precio.isEmpty() || codigo.isEmpty()){
            mostrarMensaje("Prfavor rellene todos los campos",false);
            return;
        }
        try {
            Double.parseDouble((precio));
        } catch (NumberFormatException e) {
            mostrarMensaje("El precio debe ser un número válido", false);
            return;
        }

        String json = String.format(
                "{\"nombre\":\"%s\",\"descripcion\":\"%s\",\"precio\":%s,\"codigoBarras\":\"%s\"}",
                nombre, descripcion, precio, codigo
        );
        String respuesta = ApiService.post("/productos",json);
        if(respuesta != null){
            mostrarMensaje("Producto guardado con éxito", true);
            limpiarFormulario();
            cargarProductos();
        }else{
            mostrarMensaje("Error al guardar el producto",false);
        }
    }
    @FXML
    private void buscarProducto(){
        String termino = buscarField.getText();
        if(termino.isEmpty()){
            cargarProductos();
            return;
        }
        String respuesta = ApiService.get("/productos/buscar?nombre=" + termino);
        if (respuesta != null){
            List<Producto> productos = parsearProductos(respuesta);
            tablaProductos.setItems(FXCollections.observableArrayList(productos));
        }
    }

    @FXML
    private void buscarPorCodigo() {
        String codigo = buscarField.getText();
        if (codigo.isEmpty()) {
            cargarProductos();
            return;
        }
        String respuesta = ApiService.get("/productos/buscar/codigo?codigoBarras=" + codigo);
        if (respuesta != null) {
            Gson gson = new Gson();
            Producto producto = gson.fromJson(respuesta, Producto.class);
            tablaProductos.setItems(FXCollections.observableArrayList(producto));
        } else {
            mostrarMensaje("No se encontró ningún producto con ese código", false);
        }
    }

    @FXML
    private void eliminarProducto(){
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            mostrarMensaje("Selecciona un producto de la tabla primero",false);
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmación de eliminacion");
        confirmacion.setContentText("¿Estas se guro que quieres eliminar: " + seleccionado.getNombre());
        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK){
                ApiService.delete("/productos/" + seleccionado.getIdProducto());
                mostrarMensaje("Producto eliminado",true);
                cargarProductos();
            }
        });
    }

    @FXML
    private void modificarPrecio(){
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if(seleccionado == null){
            mostrarMensaje("Por favor selecciona un producto de la tabla primero",false);
            return;
        }

        TextInputDialog dialogo = new TextInputDialog(
                String.valueOf(seleccionado.getPrecio())
        );
        dialogo.setTitle("Modificar precio");
        dialogo.setHeaderText("Producto: "+seleccionado.getNombre());
        dialogo.setContentText("Nuevo precio:");

        dialogo.showAndWait().ifPresent(nuevoPrecioStr ->{
            try{
                double nuevoPrecio = Double.parseDouble(nuevoPrecioStr);
                if (nuevoPrecio <= 0){
                    mostrarMensaje("El precio debe ser mayor a 0",false);
                    return;
                }
                //Construccion del JSON
                String json = String.format(
                        "{\"nombre\":\"%s\",\"descripcion\":\"%s\",\"precio\":%.2f,\"codigoBarras\":\"%s\"}",
                        seleccionado.getNombre(),
                        seleccionado.getDescripcion(),
                        nuevoPrecio,
                        seleccionado.getCodigoBarras()
                );

                String respuesta = ApiService.put(
                        "/productos/" + seleccionado.getIdProducto(),json
                );
                if (respuesta != null){
                    mostrarMensaje("Precio actualizado con exito",true);
                    cargarProductos();
                }else {
                    mostrarMensaje("Error al actualizar el precio",false);
                }
            }catch (NumberFormatException e){
                mostrarMensaje("Ingresa un precio valido",false);
            }
        });
    }

    @FXML
    private void limpiarFormulario(){
        nombreField.clear();
        descripcionField.clear();
        precioField.clear();
        codigoBarrasField.clear();
        mensajeProducto.setText("");
    }

    @FXML
    private void volver(){
        try{
            Stage satage = TiendaApplication.getPrimaryStage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("menu-view.fxml"));
            Scene scene = new Scene(loader.load(), 400, 500);
            satage.setScene((scene));
            satage.setTitle("Tienda Danny - Menú Principal");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void mostrarMensaje(String mensaje, boolean exito){
        mensajeProducto.setStyle(exito ? "-fx-text-fill: green;" : "-fx-text-fill: red");
        mensajeProducto.setText(mensaje);
    }

    private List<Producto> parsearProductos(String json) {
        Gson gson = new Gson();
        Type tipo = new TypeToken<List<Producto>>(){}.getType();
        return gson.fromJson(json, tipo);
    }
}