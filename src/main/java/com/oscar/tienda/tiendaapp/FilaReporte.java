package com.oscar.tienda.tiendaapp;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class FilaReporte {
    private final StringProperty col1 = new SimpleStringProperty();
    private final StringProperty col2 = new SimpleStringProperty();
    private final StringProperty col3 = new SimpleStringProperty();
    private final StringProperty col4 = new SimpleStringProperty();
    private final StringProperty col5 = new SimpleStringProperty();

    public FilaReporte(String c1, String c2, String c3, String c4, String c5) {
        col1.set(c1 != null ? c1 : "");
        col2.set(c2 != null ? c2 : "");
        col3.set(c3 != null ? c3 : "");
        col4.set(c4 != null ? c4 : "");
        col5.set(c5 != null ? c5 : "");
    }

    public FilaReporte(String c1, String c2, String c3, String c4) {
        this(c1, c2, c3, c4, "");
    }

    public FilaReporte(String c1, String c2, String c3) {
        this(c1, c2, c3, "", "");
    }

    public String getCol1() { return col1.get(); }
    public String getCol2() { return col2.get(); }
    public String getCol3() { return col3.get(); }
    public String getCol4() { return col4.get(); }
    public String getCol5() { return col5.get(); }

    public StringProperty col1Property() { return col1; }
    public StringProperty col2Property() { return col2; }
    public StringProperty col3Property() { return col3; }
    public StringProperty col4Property() { return col4; }
    public StringProperty col5Property() { return col5; }
}