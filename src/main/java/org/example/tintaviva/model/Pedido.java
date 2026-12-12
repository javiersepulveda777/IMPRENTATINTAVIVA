package org.example.tintaviva.model;

import java.time.LocalDate;

public abstract class Pedido {

    // atributos
    private String codigo, descripcion, estado;
    private int cantidad;
    private LocalDate fechaIngreso;
    private Cliente cliente;

    // Constructor
    public Pedido() {
    }

    public Pedido(String codigo, String descripcion, int cantidad, LocalDate fechaIngreso, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.fechaIngreso = fechaIngreso;
        this.estado = estado;
        this.cliente = cliente;
    }

    // metodo abstracto: cada tipo calcula su precio
    public abstract int calcularPrecioTotal();

    // Getters and Setters
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    // para mostrar el precio en la tabla
    public int getPrecioTotal() {
        return calcularPrecioTotal();
    }

    // toString
    @Override
    public String toString() {
        return "Pedido{" +
                "codigo='" + codigo + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", cantidad=" + cantidad +
                ", fechaIngreso=" + fechaIngreso +
                ", estado='" + estado + '\'' +
                ", cliente=" + cliente +
                '}';
    }
}
