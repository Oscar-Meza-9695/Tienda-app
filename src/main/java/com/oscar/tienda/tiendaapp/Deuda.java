package com.oscar.tienda.tiendaapp;

public class Deuda {
    private Long idDeuda;
    private Double total;
    private String fecha; // String para evitar problemas de conversión
    private Cliente cliente;
    private Double pagado = 0.0;    // valor por defecto
    private Double pendiente = 0.0; // valor por defecto

    public Long getIdDeuda() { return idDeuda; }
    public Double getTotal() { return total != null ? total : 0.0; }
    public String getFecha() { return fecha != null ? fecha : ""; }
    public Cliente getCliente() { return cliente; }
    public Double getPagado() { return pagado != null ? pagado : 0.0; }
    public Double getPendiente() { return pendiente != null ? pendiente : 0.0; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}