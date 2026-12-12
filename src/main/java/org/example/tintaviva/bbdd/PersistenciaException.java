package org.example.tintaviva.bbdd;

public class PersistenciaException extends RuntimeException{

    public PersistenciaException(String mensaje, Throwable causa){
        super(mensaje, causa);
    }
}
