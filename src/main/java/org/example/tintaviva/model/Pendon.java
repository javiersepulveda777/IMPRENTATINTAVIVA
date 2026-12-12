package org.example.tintaviva.model;

import java.time.LocalDate;

public class Pendon extends Pedido {

    // atributos propios
    private double ancho, alto;
    private String material;

    // Constructor
    public Pendon() {
    }

    public Pendon(String codigo, String descripcion, int cantidad, LocalDate fechaIngreso, String estado,
                  Cliente cliente, double ancho, double alto, String material) {
        super(codigo, descripcion, cantidad, fechaIngreso, estado, cliente);
        this.ancho = ancho;
        this.alto = alto;
        this.material = material;
    }

    // Getters and Setters
    public double getAncho() {
        return ancho;
    }

    public void setAncho(double ancho) {
        this.ancho = ancho;
    }

    public double getAlto() {
        return alto;
    }

    public void setAlto(double alto) {
        this.alto = alto;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    // $9.000 por metro cuadrado, mas $2.500 si es vinilo; por unidad, todo por la cantidad
    @Override
    public int calcularPrecioTotal() {
        int unitario = (int) Math.round(ancho * alto * 9000);
        if(material.equals("Vinilo")){
            unitario += 2500;
        }
        return unitario * getCantidad();
    }

    // toString
    @Override
    public String toString() {
        return "Pendon{" +
                "codigo='" + getCodigo() + '\'' +
                ", ancho=" + ancho +
                ", alto=" + alto +
                ", material='" + material + '\'' +
                '}';
    }
}
