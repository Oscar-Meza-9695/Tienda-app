package com.oscar.tienda.tiendaapp;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Stage;
import javafx.util.converter.IntegerStringConverter;

import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class VentasController {

    // ── Cliente ──
    @FXML private TextField clienteField;
    @FXML private Label clienteSeleccionado;
    @FXML private ListView<String> listaResultadosClientes;

    // ── Producto ──
    @FXML private TextField codigoField;
    @FXML private TextField nombreProductoField;
    @FXML private Label productoEncontrado;
    @FXML private ListView<String> listaResultadosProductos;

    // ── Tabla de venta ──
    @FXML private TableView<ItemVenta> tablaVenta;
    @FXML private TableColumn<ItemVenta, String> colNombre;
    @FXML private TableColumn<ItemVenta, Integer> colCantidad;
    @FXML private TableColumn<ItemVenta, Double> colPrecioUnit;
    @FXML private TableColumn<ItemVenta, Double> colSubtotal;
    @FXML private TableColumn<ItemVenta, Void> colAccion;

    // ── Cobro ──
    @FXML private Label totalLabel;
    @FXML private TextField pagoField;
    @FXML private Label mensajeVenta;

    // ── Estado interno ──
    private final ObservableList<ItemVenta> itemsVenta = FXCollections.observableArrayList();
    private Long idClienteSeleccionado = null;
    private List<Cliente> clientesEncontrados = null;
    private List<Producto> productosEncontrados = null;

    @FXML
    public void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecioUnit.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tablaVenta.setItems(itemsVenta);
        tablaVenta.setEditable(true);

        colCantidad.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colCantidad.setOnEditCommit(event -> {
            ItemVenta item = event.getRowValue();
            int nuevaCantidad = event.getNewValue();
            if (nuevaCantidad <= 0) return;
            item.setCantidad(nuevaCantidad);
            tablaVenta.refresh();
            actualizarTotal();
        });

        colAccion.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("🗑");
            {
                btn.setStyle("-fx-background-color: #e53935; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 12; -fx-padding: 3 8 3 8;");
                btn.setOnAction(e -> {
                    ItemVenta item = getTableView().getItems().get(getIndex());
                    itemsVenta.remove(item);
                    actualizarTotal();
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        codigoField.setOnAction(event -> agregarProductoPorCodigo());
        nombreProductoField.setOnAction(event -> buscarProductoPorNombre());
        clienteField.setOnAction(event -> buscarCliente());

        ocultarListaClientes();
        ocultarListaProductos();

        listaResultadosClientes.setOnMouseClicked(e -> seleccionarClienteDeLista());
        listaResultadosProductos.setOnMouseClicked(e -> seleccionarProductoDeLista());
    }

    @FXML
    private void buscarCliente() {
        String nombre = clienteField.getText().trim();
        if (nombre.isEmpty()) { ocultarListaClientes(); return; }
        try {
            String enc = URLEncoder.encode(nombre, StandardCharsets.UTF_8.toString());
            String resp = ApiService.get("/clientes/buscar?nombre=" + enc);

            if (resp != null && !resp.equals("[]")) {
                Gson gson = new Gson();
                Type tipo = new TypeToken<List<Cliente>>(){}.getType();
                clientesEncontrados = gson.fromJson(resp, tipo);

                if (clientesEncontrados.size() == 1) {
                    seleccionarCliente(clientesEncontrados.get(0));
                } else {
                    ObservableList<String> nombres = FXCollections.observableArrayList();
                    clientesEncontrados.forEach(c -> nombres.add(c.getNombre()));
                    listaResultadosClientes.setItems(nombres);
                    listaResultadosClientes.setVisible(true);
                    listaResultadosClientes.setManaged(true);
                    listaResultadosClientes.setPrefHeight(Math.min(clientesEncontrados.size() * 32, 128));
                    clienteSeleccionado.setStyle("-fx-text-fill: #1565c0; -fx-font-weight: bold;");
                    clienteSeleccionado.setText(clientesEncontrados.size() + " clientes encontrados — selecciona uno ↓");
                }
            } else {
                ocultarListaClientes();
                clientesEncontrados = null;
                idClienteSeleccionado = null;
                clienteSeleccionado.setStyle("-fx-text-fill: #e65100; -fx-font-weight: bold;");
                clienteSeleccionado.setText("No encontrado — usa '+ Agregar cliente'");
            }
        } catch (Exception e) {
            mostrarMensaje("Error al buscar cliente", false);
        }
    }

    private void seleccionarClienteDeLista() {
        int index = listaResultadosClientes.getSelectionModel().getSelectedIndex();
        if (index < 0 || clientesEncontrados == null) return;
        seleccionarCliente(clientesEncontrados.get(index));
    }

    private void seleccionarCliente(Cliente c) {
        idClienteSeleccionado = c.getIdCliente();
        clienteSeleccionado.setText("✓ " + c.getNombre());
        clienteSeleccionado.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
        ocultarListaClientes();
    }

    private void ocultarListaClientes() {
        listaResultadosClientes.setVisible(false);
        listaResultadosClientes.setManaged(false);
        listaResultadosClientes.setPrefHeight(0);
    }

    @FXML
    private void agregarCliente() {
        String nombre = clienteField.getText().trim();
        if (nombre.isEmpty()) { mostrarMensaje("Escribe el nombre del cliente", false); return; }
        String json = String.format("{\"nombre\":\"%s\"}", nombre);
        String resp = ApiService.post("/clientes", json);
        if (resp != null) {
            Gson gson = new Gson();
            Cliente nuevo = gson.fromJson(resp, Cliente.class);
            seleccionarCliente(nuevo);
            mostrarMensaje("✓ Cliente \"" + nuevo.getNombre() + "\" agregado", true);
        } else {
            mostrarMensaje("El cliente ya existe o hubo un error", false);
        }
    }

    @FXML
    public void agregarProductoPorCodigo() {
        String codigo = codigoField.getText().trim();
        if (codigo.isEmpty()) return;
        String resp = ApiService.get("/productos/buscar/codigo?codigoBarras=" + codigo);
        codigoField.clear();
        if (resp == null) {
            productoEncontrado.setStyle("-fx-text-fill: #c62828;");
            productoEncontrado.setText("✗ Código no encontrado");
            return;
        }
        agregarProductoATabla(new Gson().fromJson(resp, Producto.class));
    }

    @FXML
    private void buscarProductoPorNombre() {
        String nombre = nombreProductoField.getText().trim();
        if (nombre.isEmpty()) { ocultarListaProductos(); return; }
        try {
            String enc = URLEncoder.encode(nombre, StandardCharsets.UTF_8.toString());
            String resp = ApiService.get("/productos/buscar?nombre=" + enc);

            if (resp != null && !resp.equals("[]")) {
                Gson gson = new Gson();
                Type tipo = new TypeToken<List<Producto>>(){}.getType();
                productosEncontrados = gson.fromJson(resp, tipo);

                if (productosEncontrados.size() == 1) {
                    agregarProductoATabla(productosEncontrados.get(0));
                    nombreProductoField.clear();
                    ocultarListaProductos();
                } else {
                    ObservableList<String> nombres = FXCollections.observableArrayList();
                    productosEncontrados.forEach(p ->
                            nombres.add(p.getNombre() + " — $" + String.format("%.2f", p.getPrecio()))
                    );
                    listaResultadosProductos.setItems(nombres);
                    listaResultadosProductos.setVisible(true);
                    listaResultadosProductos.setManaged(true);
                    listaResultadosProductos.setPrefHeight(Math.min(productosEncontrados.size() * 32, 128));
                    productoEncontrado.setStyle("-fx-text-fill: #1565c0;");
                    productoEncontrado.setText(productosEncontrados.size() + " resultados — selecciona uno ↓");
                }
            } else {
                ocultarListaProductos();
                productoEncontrado.setStyle("-fx-text-fill: #c62828;");
                productoEncontrado.setText("✗ No se encontró \"" + nombre + "\"");
            }
        } catch (Exception e) {
            mostrarMensaje("Error al buscar producto", false);
        }
    }

    private void seleccionarProductoDeLista() {
        int index = listaResultadosProductos.getSelectionModel().getSelectedIndex();
        if (index < 0 || productosEncontrados == null) return;
        agregarProductoATabla(productosEncontrados.get(index));
        nombreProductoField.clear();
        ocultarListaProductos();
    }

    private void ocultarListaProductos() {
        listaResultadosProductos.setVisible(false);
        listaResultadosProductos.setManaged(false);
        listaResultadosProductos.setPrefHeight(0);
    }

    private void agregarProductoATabla(Producto producto) {
        for (ItemVenta item : itemsVenta) {
            if (item.getIdProducto().equals(producto.getIdProducto())) {
                item.incrementarCantidad();
                productoEncontrado.setStyle("-fx-text-fill: #1565c0; -fx-font-weight: bold;");
                productoEncontrado.setText("+" + producto.getNombre() + " → x" + item.getCantidad());
                tablaVenta.refresh();
                actualizarTotal();
                return;
            }
        }
        itemsVenta.add(new ItemVenta(
                producto.getIdProducto(),
                producto.getNombre(),
                1,
                producto.getPrecio()
        ));
        productoEncontrado.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
        productoEncontrado.setText("✓ " + producto.getNombre() + " agregado");
        actualizarTotal();
    }

    private void actualizarTotal() {
        double total = itemsVenta.stream().mapToDouble(ItemVenta::getSubtotal).sum();
        totalLabel.setText(String.format("$%.2f", total));
    }

    @FXML
    private void cobrarEfectivo() {
        if (itemsVenta.isEmpty()) { mostrarMensaje("Agrega productos primero", false); return; }

        double total = itemsVenta.stream().mapToDouble(ItemVenta::getSubtotal).sum();
        String pagoStr = pagoField.getText().trim();
        double pagado;
        try {
            pagado = pagoStr.isEmpty() ? total : Double.parseDouble(pagoStr);
        } catch (NumberFormatException e) {
            mostrarMensaje("Ingresa un monto válido", false); return;
        }

        if (pagado >= total) {
            // Pago completo — guardar venta normal
            if (!guardarVenta(total)) { mostrarMensaje("Error al guardar la venta", false); return; }
            double cambio = pagado - total;
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("✓ Venta completada");
            a.setHeaderText(null);
            a.setContentText(String.format("Total:   $%.2f%nPagado:  $%.2f%nCambio:  $%.2f", total, pagado, cambio));
            a.showAndWait();
            limpiarVenta();
        } else {
            // Pago parcial — requiere cliente
            if (idClienteSeleccionado == null) {
                mostrarMensaje("Para pago parcial selecciona un cliente", false); return;
            }
            double restante = total - pagado;
            Alert c = new Alert(Alert.AlertType.CONFIRMATION);
            c.setTitle("Pago parcial");
            c.setHeaderText(null);
            c.setContentText(String.format(
                    "Total:             $%.2f%nPago recibido:     $%.2f%nQueda como deuda:  $%.2f%n%n¿Confirmar?",
                    total, pagado, restante));
            final double pagoInicial = pagado;
            final double totalCompra = total; // ← captura el total real
            c.showAndWait().ifPresent(r -> {
                if (r == ButtonType.OK) registrarDeudaConPagoInicial(totalCompra, pagoInicial);
            });
        }
    }

    @FXML
    private void registrarDeuda() {
        if (itemsVenta.isEmpty()) { mostrarMensaje("Agrega productos primero", false); return; }
        if (idClienteSeleccionado == null) { mostrarMensaje("Selecciona un cliente primero", false); return; }
        double total = itemsVenta.stream().mapToDouble(ItemVenta::getSubtotal).sum();
        Alert c = new Alert(Alert.AlertType.CONFIRMATION);
        c.setTitle("Registrar deuda");
        c.setHeaderText(null);
        c.setContentText(String.format("Se registrará una deuda de $%.2f sin pago inicial.%n¿Confirmar?", total));
        c.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                // Deuda total sin pago inicial — montoDeuda = total completo
                String respDeuda = ApiService.post("/deudas", buildDeudaJson(total));
                if (respDeuda != null) {
                    mostrarMensaje("✓ Deuda registrada", true);
                    limpiarVenta();
                } else {
                    mostrarMensaje("Error al registrar la deuda", false);
                }
            }
        });
    }

    private void registrarDeudaConPagoInicial(double totalCompra, double pagoInicial) {
        // La deuda se crea con el TOTAL REAL de la compra
        String respDeuda = ApiService.post("/deudas", buildDeudaJson(totalCompra));
        if (respDeuda == null) {
            mostrarMensaje("Error al registrar la deuda", false);
            return;
        }
        try {
            JsonObject deudaJson = JsonParser.parseString(respDeuda).getAsJsonObject();
            long idDeuda = deudaJson.get("idDeuda").getAsLong();

            // El pago inicial se registra sobre la deuda
            String pagoJson = String.format(
                    "{\"deuda\":{\"idDeuda\":%d},\"monto\":%.2f,\"metodoPago\":\"Efectivo\"}",
                    idDeuda, pagoInicial
            );
            ApiService.post("/pagos", pagoJson);

            double pendiente = totalCompra - pagoInicial;
            mostrarMensaje(String.format(
                    "✓ Pago $%.2f registrado. Deuda pendiente: $%.2f",
                    pagoInicial, pendiente), true);
            limpiarVenta();

        } catch (Exception e) {
            mostrarMensaje("Deuda guardada, error al registrar pago inicial", false);
        }
    }

    private boolean guardarVenta(double total) {
        String json = String.format("{\"total\":%.2f,\"detalles\":%s}", total, buildDetallesJson());
        return ApiService.post("/ventas", json) != null;
    }

    private String buildDeudaJson(double total) {
        return String.format(
                "{\"cliente\":{\"idCliente\":%d},\"total\":%.2f,\"detalles\":%s}",
                idClienteSeleccionado, total, buildDetallesJson()
        );
    }

    private String buildDetallesJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < itemsVenta.size(); i++) {
            ItemVenta item = itemsVenta.get(i);
            sb.append(String.format(
                    "{\"producto\":{\"idProducto\":%d},\"cantidad\":%d,\"precioUnitario\":%.2f}",
                    item.getIdProducto(), item.getCantidad(), item.getPrecioUnitario()
            ));
            if (i < itemsVenta.size() - 1) sb.append(",");
        }
        return sb.append("]").toString();
    }

    @FXML
    private void cancelarVenta() {
        Alert c = new Alert(Alert.AlertType.CONFIRMATION);
        c.setTitle("Cancelar venta");
        c.setHeaderText(null);
        c.setContentText("¿Seguro? Se borrarán todos los productos agregados.");
        c.showAndWait().ifPresent(r -> { if (r == ButtonType.OK) limpiarVenta(); });
    }

    private void limpiarVenta() {
        itemsVenta.clear();
        totalLabel.setText("$0.00");
        clienteField.clear();
        codigoField.clear();
        nombreProductoField.clear();
        clienteSeleccionado.setText("");
        clienteSeleccionado.setStyle("");
        productoEncontrado.setText("");
        mensajeVenta.setText("");
        pagoField.clear();
        idClienteSeleccionado = null;
        clientesEncontrados = null;
        productosEncontrados = null;
        ocultarListaClientes();
        ocultarListaProductos();
    }

    public void mostrarMensaje(String msg, boolean exito) {
        mensajeVenta.setStyle(exito ? "-fx-text-fill: #2e7d32;" : "-fx-text-fill: #c62828;");
        mensajeVenta.setText(msg);
    }

    @FXML
    private void volver() {
        try {
            Stage stage = TiendaApplication.getPrimaryStage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("menu-view.fxml"));
            Scene scene = new Scene(loader.load(), 400, 500);
            stage.setScene(scene);
            stage.setTitle("Tienda Danny - Menu Principal");
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }
}