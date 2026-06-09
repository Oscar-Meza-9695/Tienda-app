package com.oscar.tienda.tiendaapp;

public class Producto {
    private Long idProducto;
    private String nombre;
    private String descripcion;
    private Double precio;
    private String codigoBarras;

    //Getters
    public Long getIdProducto(){ return  idProducto; }
    public String getNombre() { return nombre; }
    public  String getDescripcion(){ return descripcion;}
    public Double getPrecio(){ return precio;}
    public String getCodigoBarras(){ return codigoBarras;}
}
