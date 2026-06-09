package com.oscar.tienda.tiendaapp;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ReporteController {

    // ── Selector de reporte ──
    @FXML private ComboBox<String> comboReporte;

    // ── Filtros de periodo ──
    @FXML private HBox filtrosPeriodo;
    @FXML private ToggleGroup grupoPeriodo;
    @FXML private RadioButton rbHoy;
    @FXML private RadioButton rbSemana;
    @FXML private RadioButton rbMes;
    @FXML private RadioButton rbRango;
    @FXML private HBox panelRango;
    @FXML private DatePicker pickerDesde;
    @FXML private DatePicker pickerHasta;

    // ── Tarjetas de resumen (solo para reporte Resumen General) ──
    @FXML private VBox panelResumen;
    @FXML private Label lblVentasPeriodo;
    @FXML private Label lblNumVentas;
    @FXML private Label lblPagosRecibidos;
    @FXML private Label lblTotalCaja;
    @FXML private Label lblDeudaTotal;

    // ── Tabla genérica ──
    @FXML private VBox panelTabla;
    @FXML private TableView<FilaReporte> tablaReporte;
    @FXML private TableColumn<FilaReporte, String> col1;
    @FXML private TableColumn<FilaReporte, String> col2;
    @FXML private TableColumn<FilaReporte, String> col3;
    @FXML private TableColumn<FilaReporte, String> col4;
    @FXML private TableColumn<FilaReporte, String> col5;

    @FXML private Label lblEstado;
    @FXML private Label lblTotales;

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_DIA   = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        comboReporte.getItems().addAll(
                "📊  Resumen general",
                "🧾  Ventas del período",
                "🏆  Productos más vendidos",
                "⚠   Clientes con deuda",
                "💵  Historial de pagos",
                "💳  Métodos de pago"
        );
        comboReporte.getSelectionModel().selectFirst();

        // Columnas de la tabla
        col1.setCellValueFactory(new PropertyValueFactory<>("col1"));
        col2.setCellValueFactory(new PropertyValueFactory<>("col2"));
        col3.setCellValueFactory(new PropertyValueFactory<>("col3"));
        col4.setCellValueFactory(new PropertyValueFactory<>("col4"));
        col5.setCellValueFactory(new PropertyValueFactory<>("col5"));

        // Rango de fechas: por defecto último mes
        pickerDesde.setValue(LocalDate.now().minusMonths(1));
        pickerHasta.setValue(LocalDate.now());

        // Mostrar/ocultar panel de rango
        panelRango.setVisible(false);
        panelRango.setManaged(false);
        rbRango.selectedProperty().addListener((obs, old, val) -> {
            panelRango.setVisible(val);
            panelRango.setManaged(val);
        });

        // Al cambiar reporte → actualizar si el reporte de deuda no necesita filtro de fecha
        comboReporte.setOnAction(e -> onComboChanged());

        // Generar el primer reporte al abrir
        generarReporte();
    }

    private void onComboChanged() {
        String seleccion = comboReporte.getValue();
        // "Clientes con deuda" no tiene filtro de periodo (siempre muestra el estado actual)
        boolean tienePeriodo = !seleccion.contains("Clientes con deuda");
        filtrosPeriodo.setVisible(tienePeriodo);
        filtrosPeriodo.setManaged(tienePeriodo);
        generarReporte();
    }

    @FXML
    private void generarReporte() {
        String seleccion = comboReporte.getValue();
        if (seleccion == null) return;

        setEstado("Cargando...", false);

        if (seleccion.contains("Resumen")) {
            cargarResumen();
        } else if (seleccion.contains("Ventas")) {
            cargarVentas();
        } else if (seleccion.contains("Productos")) {
            cargarTopProductos();
        } else if (seleccion.contains("Clientes")) {
            cargarClientesDeuda();
        } else if (seleccion.contains("Historial")) {
            cargarHistorialPagos();
        } else if (seleccion.contains("Métodos")) {
            cargarMetodosPago();
        }
    }

    private void cargarResumen() {
        String periodo = getPeriodo();
        String respuesta = ApiService.get("/reportes/resumen?periodo=" + periodo);

        panelResumen.setVisible(true);
        panelResumen.setManaged(true);
        panelTabla.setVisible(false);
        panelTabla.setManaged(false);

        if (respuesta == null) {
            setEstado("Error al cargar el resumen", true);
            return;
        }

        JsonObject obj = JsonParser.parseString(respuesta).getAsJsonObject();
        double ingresoVentas = obj.get("ingresoVentas").getAsDouble();
        long   numVentas     = obj.get("numVentas").getAsLong();
        double ingresosPagos = obj.get("ingresosPagos").getAsDouble();
        double totalCaja     = obj.get("totalCaja").getAsDouble();
        double deudaTotal    = obj.get("deudaTotal").getAsDouble();

        lblVentasPeriodo.setText(String.format("$%.2f", ingresoVentas));
        lblNumVentas.setText(String.valueOf(numVentas));
        lblPagosRecibidos.setText(String.format("$%.2f", ingresosPagos));
        lblTotalCaja.setText(String.format("$%.2f", totalCaja));
        lblDeudaTotal.setText(String.format("$%.2f", deudaTotal));

        setEstado("Resumen actualizado — " + periodoLabel(), false);
    }

    private void cargarVentas() {
        String url = "/reportes/ventas" + getQueryParams();
        String respuesta = ApiService.get(url);

        mostrarTabla();
        configurarColumnas("# Venta", "Fecha", "Productos", "Total", "");

        if (respuesta == null || respuesta.equals("[]")) {
            setEstado("Sin ventas en este período", true);
            tablaReporte.setItems(FXCollections.observableArrayList());
            lblTotales.setText("");
            return;
        }

        JsonArray arr = JsonParser.parseString(respuesta).getAsJsonArray();
        ObservableList<FilaReporte> filas = FXCollections.observableArrayList();
        double sumaTotal = 0;

        for (JsonElement el : arr) {
            JsonObject obj = el.getAsJsonObject();
            String fecha = formatearFecha(obj.get("fecha").getAsString());
            double total = obj.get("total").getAsDouble();
            sumaTotal += total;
            filas.add(new FilaReporte(
                    "#" + obj.get("idVenta").getAsLong(),
                    fecha,
                    obj.get("productos").getAsInt() + " prod.",
                    String.format("$%.2f", total)
            ));
        }

        tablaReporte.setItems(filas);
        lblTotales.setText(String.format("Total: %d ventas  |  Ingresos: $%.2f", filas.size(), sumaTotal));
        setEstado("", false);
    }

    private void cargarTopProductos() {
        String url = "/reportes/productos-top" + getQueryParams();
        String respuesta = ApiService.get(url);

        mostrarTabla();
        configurarColumnas("Producto", "Unidades vendidas", "Total generado", "", "");

        if (respuesta == null || respuesta.equals("[]")) {
            setEstado("Sin ventas en este período", true);
            tablaReporte.setItems(FXCollections.observableArrayList());
            lblTotales.setText("");
            return;
        }

        JsonArray arr = JsonParser.parseString(respuesta).getAsJsonArray();
        ObservableList<FilaReporte> filas = FXCollections.observableArrayList();
        long totalUnidades = 0;
        double totalIngresos = 0;
        int pos = 1;

        for (JsonElement el : arr) {
            JsonObject obj = el.getAsJsonObject();
            long unidades = obj.get("unidadesVendidas").getAsLong();
            double ingresos = obj.get("totalIngresos").getAsDouble();
            totalUnidades += unidades;
            totalIngresos += ingresos;

            String medalla = pos == 1 ? "🥇 " : pos == 2 ? "🥈 " : pos == 3 ? "🥉 " : pos + ". ";
            filas.add(new FilaReporte(
                    medalla + obj.get("producto").getAsString(),
                    unidades + " uds.",
                    String.format("$%.2f", ingresos)
            ));
            pos++;
        }

        tablaReporte.setItems(filas);
        lblTotales.setText(String.format(
                "%d productos distintos  |  %d unidades  |  $%.2f en ventas",
                filas.size(), totalUnidades, totalIngresos
        ));
        setEstado("", false);
    }

    private void cargarClientesDeuda() {
        String respuesta = ApiService.get("/reportes/clientes-deuda");

        mostrarTabla();
        configurarColumnas("Cliente", "Total deuda", "Pagado", "Pendiente", "");

        if (respuesta == null || respuesta.equals("[]")) {
            setEstado("✓ Sin clientes con deuda pendiente", false);
            tablaReporte.setItems(FXCollections.observableArrayList());
            lblTotales.setText("");
            return;
        }

        JsonArray arr = JsonParser.parseString(respuesta).getAsJsonArray();
        ObservableList<FilaReporte> filas = FXCollections.observableArrayList();
        double totalPendiente = 0;

        for (JsonElement el : arr) {
            JsonObject obj = el.getAsJsonObject();
            double pendiente = obj.get("pendiente").getAsDouble();
            totalPendiente += pendiente;
            filas.add(new FilaReporte(
                    obj.get("cliente").getAsString(),
                    String.format("$%.2f", obj.get("totalDeuda").getAsDouble()),
                    String.format("$%.2f", obj.get("pagado").getAsDouble()),
                    String.format("$%.2f", pendiente)
            ));
        }

        tablaReporte.setItems(filas);
        lblTotales.setText(String.format(
                "%d clientes con deuda  |  Total pendiente: $%.2f",
                filas.size(), totalPendiente
        ));
        setEstado("", false);
    }

    private void cargarHistorialPagos() {
        String url = "/reportes/pagos" + getQueryParams();
        String respuesta = ApiService.get(url);

        mostrarTabla();
        configurarColumnas("# Pago", "Fecha", "Cliente", "Método", "Monto");

        if (respuesta == null || respuesta.equals("[]")) {
            setEstado("Sin pagos en este período", true);
            tablaReporte.setItems(FXCollections.observableArrayList());
            lblTotales.setText("");
            return;
        }

        JsonArray arr = JsonParser.parseString(respuesta).getAsJsonArray();
        ObservableList<FilaReporte> filas = FXCollections.observableArrayList();
        double totalCobrado = 0;

        for (JsonElement el : arr) {
            JsonObject obj = el.getAsJsonObject();
            double monto = obj.get("monto").getAsDouble();
            totalCobrado += monto;
            filas.add(new FilaReporte(
                    "#" + obj.get("idPago").getAsLong(),
                    formatearFecha(obj.get("fecha").getAsString()),
                    obj.get("cliente").getAsString(),
                    obj.get("metodoPago").getAsString(),
                    String.format("$%.2f", monto)
            ));
        }

        tablaReporte.setItems(filas);
        lblTotales.setText(String.format(
                "%d pagos recibidos  |  Total cobrado: $%.2f",
                filas.size(), totalCobrado
        ));
        setEstado("", false);
    }

    private void cargarMetodosPago() {
        String url = "/reportes/metodos-pago" + getQueryParams();
        String respuesta = ApiService.get(url);

        mostrarTabla();
        configurarColumnas("Método de pago", "Cantidad de pagos", "Total cobrado", "", "");

        if (respuesta == null || respuesta.equals("[]")) {
            setEstado("Sin pagos en este período", true);
            tablaReporte.setItems(FXCollections.observableArrayList());
            lblTotales.setText("");
            return;
        }

        JsonArray arr = JsonParser.parseString(respuesta).getAsJsonArray();
        ObservableList<FilaReporte> filas = FXCollections.observableArrayList();

        for (JsonElement el : arr) {
            JsonObject obj = el.getAsJsonObject();
            filas.add(new FilaReporte(
                    obj.get("metodo").getAsString(),
                    obj.get("cantidad").getAsLong() + " pagos",
                    String.format("$%.2f", obj.get("total").getAsDouble())
            ));
        }

        tablaReporte.setItems(filas);
        lblTotales.setText(periodoLabel());
        setEstado("", false);
    }

    private void configurarColumnas(String t1, String t2, String t3, String t4, String t5) {
        col1.setText(t1); col1.setVisible(!t1.isEmpty());
        col2.setText(t2); col2.setVisible(!t2.isEmpty());
        col3.setText(t3); col3.setVisible(!t3.isEmpty());
        col4.setText(t4); col4.setVisible(!t4.isEmpty());
        col5.setText(t5); col5.setVisible(!t5.isEmpty());
    }

    private void mostrarTabla() {
        panelResumen.setVisible(false);
        panelResumen.setManaged(false);
        panelTabla.setVisible(true);
        panelTabla.setManaged(true);
    }

    private String getPeriodo() {
        if (rbSemana != null && rbSemana.isSelected()) return "semana";
        if (rbMes     != null && rbMes.isSelected())    return "mes";
        return "hoy";
    }

    private String getQueryParams() {
        if (rbRango != null && rbRango.isSelected()) {
            LocalDate desde = pickerDesde.getValue();
            LocalDate hasta = pickerHasta.getValue();
            if (desde != null && hasta != null) {
                return String.format("?desde=%s&hasta=%s", desde, hasta);
            }
        }
        return "?periodo=" + getPeriodo();
    }

    private String periodoLabel() {
        if (rbRango != null && rbRango.isSelected()) {
            return "Del " + pickerDesde.getValue() + " al " + pickerHasta.getValue();
        }
        return switch (getPeriodo()) {
            case "semana" -> "Últimos 7 días";
            case "mes"    -> "Este mes";
            default       -> "Hoy";
        };
    }

    private String formatearFecha(String fechaStr) {
        try {
            LocalDateTime ldt = LocalDateTime.parse(fechaStr.substring(0, 19));
            return ldt.format(FMT_FECHA);
        } catch (Exception e) {
            return fechaStr;
        }
    }

    private void setEstado(String msg, boolean esError) {
        lblEstado.setText(msg);
        lblEstado.setStyle(esError ? "-fx-text-fill: #c62828;" : "-fx-text-fill: #555;");
    }

    @FXML
    private void volver() {
        try {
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