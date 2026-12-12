package org.example.tintaviva.model;

import java.time.LocalDate;

public class Afiche extends Pedido implements Laminable {

    // atributos propios
    private String tamano, tipoPapel;
    private boolean laminado;

    // Constructor
    public Afiche() {
    }

    public Afiche(String codigo, String descripcion, int cantidad, LocalDate fechaIngreso, String estado,
                  Cliente cliente, String tamano, String tipoPapel, boolean laminado) {
        super(codigo, descripcion, cantidad, fechaIngreso, estado, cliente);
        this.tamano = tamano;
        this.tipoPapel = tipoPapel;
        this.laminado = laminado;
    }

    // Getters and Setters
    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public String getTipoPapel() {
        return tipoPapel;
    }

    public void setTipoPapel(String tipoPapel) {
        this.tipoPapel = tipoPapel;
    }

    @Override
    public boolean isLaminado() {
        return laminado;
    }

    public void setLaminado(boolean laminado) {
        this.laminado = laminado;
    }

    @Override
    public int calcularRecargoLaminado() {
        if(laminado){
            return 500;
        }
        return 0;
    }

    // precio unitario por tamaño, mas papel, mas laminado; todo por la cantidad
    @Override
    public int calcularPrecioTotal() {
        int precioTamano;
        if(tamano.equals("A3")){
            precioTamano = 1200;
        }else if(tamano.equals("A2")){
            precioTamano = 2200;
        }else{
            precioTamano = 3500;
        }

        int recargoPapel = 0;
        if(tipoPapel.equals("Couché")){
            recargoPapel = 300;
        }else if(tipoPapel.equals("Opalina")){
            recargoPapel = 500;
        }

        int unitario = precioTamano + recargoPapel + calcularRecargoLaminado();
        return unitario * getCantidad();
    }

    // toString
    @Override
    public String toString() {
        return "Afiche{" +
                "codigo='" + getCodigo() + '\'' +
                ", tamano='" + tamano + '\'' +
                ", tipoPapel='" + tipoPapel + '\'' +
                ", laminado=" + laminado +
                '}';
    }
}
