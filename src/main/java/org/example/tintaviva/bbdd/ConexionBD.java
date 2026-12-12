package org.example.tintaviva.bbdd;

// imports de clases de sql
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/imprenta_tinta_viva";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // CREAMOS UN CONSTRUCTOR
    private ConexionBD(){
        // vacio
    }

    // crear metodo que me permita establecer la conexion
    public static Connection obtenerConexion(){
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        }catch (SQLException e){
            throw new PersistenciaException("No fue Posible conectarse a la base de datos.", e);
        }
    }

    // metodo para cerrar la conexion
    public static void cerrar(Connection conexion){
        try {
            conexion.close();
        }catch (SQLException e){
            throw new PersistenciaException("No fue Posible cerrar la conexión.", e);
        }
    }
}
