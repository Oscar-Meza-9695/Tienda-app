module com.oscar.tienda.tiendaapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.google.gson;
    requires java.desktop;

    opens com.oscar.tienda.tiendaapp to javafx.fxml, com.google.gson;
    exports com.oscar.tienda.tiendaapp;
}