package com.oscar.tienda.tiendaapp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class DeudaController {
    @FXML private TextField nuevoClienteField;
    @FXML private TextField buscarClienteField;
    @FXML private Label mensajeCliente;
    @FXML private Label mensajeDeuda;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Long> colIdCliente;
    @FXML private TableColumn<Cliente, String> colNombreCliente;
    @FXML private TableView<Deuda> tablaDeudas;
    @FXML private TableColumn<Deuda, Long> colIdDeuda;
    @FXML private TableColumn<Deuda, String> colFechaDeuda;
    @FXML private TableColumn<Deuda, Double> colTotalDeuda;
    @FXML private TableColumn<Deuda, Double> colPagado;
    @FXML private TableColumn<Deuda, Double> colPendiente;
    @FXML private Label total;
    @FXML private TableColumn<Deuda, Void> colDetalle;

    @FXML
    public void initialize(){
        // Clientes
        colIdCliente.setCellValueFactory(new PropertyValueFactory<>("idCliente"));
        colNombreCliente.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        // Deudas
        colIdDeuda.setCellValueFactory(new PropertyValueFactory<>("idDeuda"));
        colFechaDeuda.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colTotalDeuda.setCellValueFactory(new PropertyValueFactory<>("total"));
        colPagado.setCellValueFactory(new PropertyValueFactory<>("pagado"));
        colPendiente.setCellValueFactory(new PropertyValueFactory<>("pendiente"));

        colDetalle.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Ver detalles");
            {
                btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
                btn.setOnAction(e -> {
                    Deuda deuda = getTableView().getItems().get(getIndex());
                    mostrarDetallesDeuda(deuda);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        cargarClientes();
    }

    @FXML
    public void cargarClientes(){
        String respuesta = ApiService.get("/clientes");
        if(respuesta != null){
            Gson gson = new Gson();
            Type tipo = new TypeToken<List<Cliente>>(){}.getType();
            List<Cliente> clientes = gson.fromJson(respuesta, tipo);
            tablaClientes.setItems(FXCollections.observableArrayList(clientes));
        }
    }

    @FXML
    private void buscarCliente(){
        String nombre = buscarClienteField.getText().trim();
        if(nombre.isEmpty()){
            cargarClientes();
            return;
        }

        try {
            String nombreCodificado = URLEncoder.encode(nombre, StandardCharsets.UTF_8.toString());
            String respuesta = ApiService.get("/clientes/buscar?nombre=" + nombreCodificado);

            if (respuesta != null && !respuesta.equals("[]")){
                Gson gson = new Gson();
                Type tipo = new TypeToken<List<Cliente>>(){}.getType();
                List<Cliente> clientes = gson.fromJson(respuesta, tipo);
                tablaClientes.setItems(FXCollections.observableArrayList(clientes));
            } else {
                mostrarMensajeCliente("Cliente no encontrado", false);
                tablaClientes.setItems(FXCollections.observableArrayList());
            }
        } catch (Exception e) {
            mostrarMensajeCliente("Error al procesar la búsqueda", false);
        }
    }

    @FXML
    private void agregarCliente(){
        String nombre = nuevoClienteField.getText().trim();
        if (nombre.isEmpty()){
            mostrarMensajeCliente("Escriba el nombre de cliente", false);
            return;
        }
        String json = String.format("{\"nombre\":\"%s\"}", nombre);
        String respuesta = ApiService.post("/clientes", json);
        if (respuesta != null){
            mostrarMensajeCliente("Cliente agregado con éxito", true);
            nuevoClienteField.clear();
            cargarClientes();
        } else {
            mostrarMensajeCliente("Error al agregar el cliente", false);
        }
    }

    @FXML
    private void verDeudas() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensajeDeuda("Por favor seleccione a un cliente", false);
            return;
        }
        try {
            String nombreCodificado = URLEncoder.encode(
                    seleccionado.getNombre(), StandardCharsets.UTF_8.toString()
            );
            String respuesta = ApiService.get("/deudas/buscar?nombre=" + nombreCodificado);

            if (respuesta != null && !respuesta.equals("[]")) {
                Gson gson = new GsonBuilder()
                        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
                        .create();

                Type tipo = new TypeToken<List<Deuda>>(){}.getType();
                List<Deuda> deudas = gson.fromJson(respuesta, tipo);

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                deudas.forEach(d -> {
                    if (d.getFecha() != null && !d.getFecha().isEmpty()) {
                        try {
                            LocalDateTime ldt = LocalDateTime.parse(d.getFecha().substring(0, 19));
                            d.setFecha(ldt.format(formatter));
                        } catch (Exception e) {
                            System.out.println("Error formateando fecha: " + e.getMessage());
                        }
                    }
                });

                System.out.println("JSON recibido: " + respuesta);
                tablaDeudas.setItems(FXCollections.observableArrayList(deudas));
                actualizarEstadoCliente(seleccionado.getNombre());
            } else {
                mostrarMensajeDeuda("Este cliente no tiene deudas", false);
                tablaDeudas.setItems(FXCollections.observableArrayList());
                total.setText("Sin adeudos");
                total.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: green;");
            }
        } catch (Exception e) {
            mostrarMensajeDeuda("Error al cargar deudas", false);
            System.out.println("Error verDeudas: " + e.getMessage());
        }

    }

    @FXML
    private void registrarPago() {
        Deuda deudaSeleccionada = tablaDeudas.getSelectionModel().getSelectedItem();
        if (deudaSeleccionada == null) {
            mostrarMensajeDeuda("Seleccione una deuda primero", false);
            return;
        }

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Registrar pago");
        dialogo.setHeaderText("Deuda total: $" + String.format("%.2f", deudaSeleccionada.getTotal())
                + "   |   Pendiente: $" + String.format("%.2f", deudaSeleccionada.getPendiente()));

        TextField montoField = new TextField();
        montoField.setPromptText("Monto a pagar");

        ComboBox<String> metodoBox = new ComboBox<>();
        metodoBox.getItems().addAll("Efectivo", "Transferencia", "Tarjeta");
        metodoBox.setValue("Efectivo");

        VBox contenido = new VBox(10,
                new Label("Monto:"), montoField,
                new Label("Método de pago:"), metodoBox
        );
        contenido.setPadding(new Insets(10));
        dialogo.getDialogPane().setContent(contenido);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialogo.showAndWait().ifPresent(resultado -> {
            if (resultado == ButtonType.OK) {
                try {
                    double monto = Double.parseDouble(montoField.getText().trim());
                    String metodo = metodoBox.getValue();

                    if (monto <= 0) {
                        mostrarMensajeDeuda("El monto debe ser mayor a 0", false);
                        return;
                    }

                    String json = String.format(
                            "{\"deuda\":{\"idDeuda\":%d},\"monto\":%.2f,\"metodoPago\":\"%s\"}",
                            deudaSeleccionada.getIdDeuda(), monto, metodo
                    );

                    String respuesta = ApiService.post("/pagos", json);
                    if (respuesta != null) {
                        mostrarMensajeDeuda(
                                String.format("✓ Pago de $%.2f en %s realizado con éxito", monto, metodo),
                                true
                        );
                        verDeudas();
                    } else {
                        mostrarMensajeDeuda("Error al realizar el pago", false);
                    }
                } catch (NumberFormatException e) {
                    mostrarMensajeDeuda("Ingresa un número válido", false);
                }
            }
        });
    }

    private void mostrarMensajeCliente(String mensaje, boolean exito){
        mensajeCliente.setStyle(exito ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        mensajeCliente.setText(mensaje);
    }

    private void mostrarMensajeDeuda(String mensaje, boolean exito){
        mensajeDeuda.setStyle(exito ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        mensajeDeuda.setText(mensaje);
    }

    /**
     * Calcula el total pendiente del cliente y muestra si tiene adeudo o saldo a favor.
     */
    private void actualizarEstadoCliente(String nombreCliente) {
        try {
            String nombreCodificado = URLEncoder.encode(nombreCliente, StandardCharsets.UTF_8.toString());
            String respuesta = ApiService.get("/deudas/total-cliente?nombre=" + nombreCodificado);

            if (respuesta != null) {
                double totalDeuda = Double.parseDouble(respuesta);

                if (totalDeuda > 0) {
                    total.setText(String.format("⚠ Adeudo pendiente: $%.2f", totalDeuda));
                    total.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #d32f2f;");
                } else if (totalDeuda < 0) {
                    total.setText(String.format("✓ Saldo a favor: $%.2f", Math.abs(totalDeuda)));
                    total.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #388e3c;");
                } else {
                    total.setText("✓ Sin adeudos - Al corriente");
                    total.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #388e3c;");
                }
            }
        } catch (Exception e) {
            System.out.println("Error al obtener el total: " + e.getMessage());
            total.setText("Total acumulado: $0.00");
            total.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #333;");
        }
    }

    /**
     * Muestra un diálogo con:
     * - Fecha y monto de la deuda
     * - Productos que pidió (con cantidad y subtotal)
     * - Historial de pagos (fecha, monto, método: efectivo/transferencia)
     */
    private void mostrarDetallesDeuda(Deuda deuda) {
        // 1. Obtener productos
        String respProductos = ApiService.get("/deudas/" + deuda.getIdDeuda() + "/detalles");
        // 2. Obtener pagos
        String respPagos = ApiService.get("/deudas/" + deuda.getIdDeuda() + "/pagos");

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Detalle de deuda #" + deuda.getIdDeuda());
        alerta.setHeaderText("Fecha: " + deuda.getFecha()
                + "   |   Total: $" + String.format("%.2f", deuda.getTotal()));

        StringBuilder contenido = new StringBuilder();

        // Sección productos
        contenido.append("──── PRODUCTOS ────\n");
        if (respProductos != null && !respProductos.isEmpty()) {
            contenido.append(respProductos);
        } else {
            contenido.append("Sin productos registrados\n");
        }

        // Sección pagos
        contenido.append("\n──── PAGOS REALIZADOS ────\n");
        if (respPagos != null && !respPagos.isEmpty() && !respPagos.equals("[]")) {
            contenido.append(respPagos);
        } else {
            contenido.append("Sin pagos registrados\n");
        }

        // Resumen
        contenido.append("\n──── RESUMEN ────\n");
        contenido.append(String.format("Total deuda:  $%.2f%n", deuda.getTotal()));
        contenido.append(String.format("Pagado:       $%.2f%n", deuda.getPagado()));
        contenido.append(String.format("Pendiente:    $%.2f%n", deuda.getPendiente()));

        alerta.setContentText(contenido.toString());

        // Hacer el diálogo más ancho para que se vea bien
        alerta.getDialogPane().setMinWidth(420);
        alerta.showAndWait();
    }

    @FXML
    private void volver(){
        try{
            Stage stage = TiendaApplication.getPrimaryStage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("menu-view.fxml"));
            Scene scene = new Scene(loader.load(), 400, 500);
            stage.setScene(scene);
            stage.setTitle("Tienda Danny - Menu Principal");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}