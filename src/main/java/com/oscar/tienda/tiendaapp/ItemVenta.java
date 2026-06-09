package com.oscar.tienda.tiendaapp;

import javafx.beans.property.*;

public class ItemVenta {
    private final StringProperty nombre;
    private final IntegerProperty cantidad;
    private final DoubleProperty precioUnitario;
    private final DoubleProperty subtotal;
    private Long idProducto;

    public ItemVenta(Long idProducto, String nombre, int cantidad, double precio){
        this.idProducto = idProducto;
        this.nombre = new SimpleStringProperty(nombre);
        this.cantidad = new SimpleIntegerProperty(cantidad);
        this.precioUnitario = new SimpleDoubleProperty(precio);
        this.subtotal = new SimpleDoubleProperty(cantidad*precio);
    }

    //Geters
    public String getNombre(){ return nombre.get();}
    public int getCantidad(){ return cantidad.get();}
    public double getPrecioUnitario(){ return precioUnitario.get();}
    public double getSubtotal(){ return subtotal.get();}
    public Long getIdProducto(){ return idProducto;}

    //Setter
    public void setCantidad(int nuevaCantidad){
        cantidad.set(nuevaCantidad);
        subtotal.set(nuevaCantidad * precioUnitario.get());
    }

    //Propiedades
    public StringProperty nombreProperty(){ return nombre;}
    public IntegerProperty cantidadProperty(){ return cantidad;}
    public DoubleProperty precioUnitarioProperty(){ return  precioUnitario;}
    public DoubleProperty subtotalProperty(){ return subtotal;}

    //Metodo para incrementar la cantidad
    public void incrementarCantidad(){
        cantidad.set(cantidad.get() + 1);
        subtotal.set(cantidad.get() * precioUnitario.get());
    }
}