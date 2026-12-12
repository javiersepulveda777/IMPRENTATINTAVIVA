package org.example.tintaviva.model;

import java.time.LocalDate;

public class Libro extends Pedido implements Laminable {

    // atributos propios
    private int paginas;
    private String encuadernacion;
    private boolean laminado;

    // Constructor
    public Libro() {
    }

    public Libro(String codigo, String descripcion, int cantidad, LocalDate fechaIngreso, String estado,
                 Cliente cliente, int paginas, String encuadernacion, boolean laminado) {
        super(codigo, descripcion, cantidad, fechaIngreso, estado, cliente);
        this.paginas = paginas;
        this.encuadernacion = encuadernacion;
        this.laminado = laminado;
    }

    // Getters and Setters
    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        this.paginas = paginas;
    }

    public String getEncuadernacion() {
        return encuadernacion;
    }

    public void setEncuadernacion(String encuadernacion) {
        this.encuadernacion = encuadernacion;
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
            return 800;
        }
        return 0;
    }

    // $30 por pagina, mas encuadernacion, mas laminado de tapa; por unidad, todo por la cantidad
    @Override
    public int calcularPrecioTotal() {
        int precioEncuadernacion;
        if(encuadernacion.equals("Corchete")){
            precioEncuadernacion = 400;
        }else if(encuadernacion.equals("Anillado")){
            precioEncuadernacion = 1500;
        }else{
            precioEncuadernacion = 5000;
        }

        int unitario = paginas * 30 + precioEncuadernacion + calcularRecargoLaminado();
        return unitario * getCantidad();
    }

    // toString
    @Override
    public String toString() {
        return "Libro{" +
                "codigo='" + getCodigo() + '\'' +
                ", paginas=" + paginas +
                ", encuadernacion='" + encuadernacion + '\'' +
                ", laminado=" + laminado +
                '}';
    }
}
