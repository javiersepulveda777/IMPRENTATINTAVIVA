package org.example.tintaviva.dao;

import org.example.tintaviva.bbdd.ConexionBD;
import org.example.tintaviva.bbdd.PersistenciaException;
import org.example.tintaviva.model.Afiche;
import org.example.tintaviva.model.Cliente;
import org.example.tintaviva.model.Libro;
import org.example.tintaviva.model.Pedido;
import org.example.tintaviva.model.Pendon;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    // metodo para insertar datos
    public void insertar(Pedido pedido) {

        String query = "INSERT INTO pedido " +
                "(codigo,tipo,descripcion,cantidad,fecha_ingreso,estado,rut_cliente," +
                "tamano,tipo_papel,laminado,ancho,alto,material,paginas,encuadernacion) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        // datos propios de cada tipo; los que no corresponden quedan vacios
        String tamano = "", tipoPapel = "", material = "", encuadernacion = "";
        boolean laminado = false;
        double ancho = 0, alto = 0;
        int paginas = 0;

        if(pedido instanceof Afiche){
            Afiche afiche = (Afiche) pedido;
            tamano = afiche.getTamano();
            tipoPapel = afiche.getTipoPapel();
            laminado = afiche.isLaminado();
        }else if(pedido instanceof Pendon){
            Pendon pendon = (Pendon) pedido;
            ancho = pendon.getAncho();
            alto = pendon.getAlto();
            material = pendon.getMaterial();
        }else if(pedido instanceof Libro){
            Libro libro = (Libro) pedido;
            paginas = libro.getPaginas();
            encuadernacion = libro.getEncuadernacion();
            laminado = libro.isLaminado();
        }

        String queryBuscarCliente = "SELECT rut FROM cliente WHERE rut = ?";
        String queryCliente = "INSERT INTO cliente (rut,nombre,telefono,correo) VALUES (?,?,?,?)";

        try(Connection conexion = ConexionBD.obtenerConexion()){

            // guardar el cliente solo si no existe
            boolean existeCliente;

            try(PreparedStatement psBuscar = conexion.prepareStatement(queryBuscarCliente)){
                psBuscar.setString(1, pedido.getCliente().getRut());

                try(ResultSet rs = psBuscar.executeQuery()){
                    existeCliente = rs.next();
                }
            }

            if(!existeCliente){
                try(PreparedStatement psCliente = conexion.prepareStatement(queryCliente)){
                    psCliente.setString(1, pedido.getCliente().getRut());
                    psCliente.setString(2, pedido.getCliente().getNombre());
                    psCliente.setString(3, pedido.getCliente().getTelefono());
                    psCliente.setString(4, pedido.getCliente().getCorreo());

                    psCliente.executeUpdate();
                }
            }

            // guardar el pedido
            try(PreparedStatement ps = conexion.prepareStatement(query)){

                ps.setString(1, pedido.getCodigo());
                ps.setString(2, pedido.getCodigo().substring(0, 3));
                ps.setString(3, pedido.getDescripcion());
                ps.setInt(4, pedido.getCantidad());
                ps.setDate(5, java.sql.Date.valueOf(pedido.getFechaIngreso()));
                ps.setString(6, pedido.getEstado());
                ps.setString(7, pedido.getCliente().getRut());
                ps.setString(8, tamano);
                ps.setString(9, tipoPapel);
                ps.setBoolean(10, laminado);
                ps.setDouble(11, ancho);
                ps.setDouble(12, alto);
                ps.setString(13, material);
                ps.setInt(14, paginas);
                ps.setString(15, encuadernacion);

                ps.executeUpdate();
            }

        }catch (SQLException e){
            throw new PersistenciaException("Error al guardar un pedido.", e);
        }

    }

    // metodo listar
    public List<Pedido> listar(){

        List<Pedido> pedidos = new ArrayList<>();
        String query = "SELECT p.*, c.nombre, c.telefono, c.correo " +
                "FROM pedido p INNER JOIN cliente c ON p.rut_cliente = c.rut " +
                "ORDER BY p.codigo";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()){

            while(rs.next()){

                Cliente cliente = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                String tipo = rs.getString("tipo");

                if(tipo.equals("AFI")){
                    pedidos.add(new Afiche(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad"),
                            rs.getDate("fecha_ingreso").toLocalDate(),
                            rs.getString("estado"),
                            cliente,
                            rs.getString("tamano"),
                            rs.getString("tipo_papel"),
                            rs.getBoolean("laminado")
                    ));
                }else if(tipo.equals("PEN")){
                    pedidos.add(new Pendon(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad"),
                            rs.getDate("fecha_ingreso").toLocalDate(),
                            rs.getString("estado"),
                            cliente,
                            rs.getDouble("ancho"),
                            rs.getDouble("alto"),
                            rs.getString("material")
                    ));
                }else{
                    pedidos.add(new Libro(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad"),
                            rs.getDate("fecha_ingreso").toLocalDate(),
                            rs.getString("estado"),
                            cliente,
                            rs.getInt("paginas"),
                            rs.getString("encuadernacion"),
                            rs.getBoolean("laminado")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los pedidos.", e);
        }

        return pedidos;
    }

    // metodo buscar pedido
    public Pedido buscar(String codigo){

        String query = "SELECT p.*, c.nombre, c.telefono, c.correo " +
                "FROM pedido p INNER JOIN cliente c ON p.rut_cliente = c.rut " +
                "WHERE p.codigo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)){

            ps.setString(1, codigo);

            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){

                    Cliente cliente = new Cliente(
                            rs.getString("rut_cliente"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );

                    String tipo = rs.getString("tipo");

                    if(tipo.equals("AFI")){
                        return new Afiche(
                                rs.getString("codigo"),
                                rs.getString("descripcion"),
                                rs.getInt("cantidad"),
                                rs.getDate("fecha_ingreso").toLocalDate(),
                                rs.getString("estado"),
                                cliente,
                                rs.getString("tamano"),
                                rs.getString("tipo_papel"),
                                rs.getBoolean("laminado")
                        );
                    }else if(tipo.equals("PEN")){
                        return new Pendon(
                                rs.getString("codigo"),
                                rs.getString("descripcion"),
                                rs.getInt("cantidad"),
                                rs.getDate("fecha_ingreso").toLocalDate(),
                                rs.getString("estado"),
                                cliente,
                                rs.getDouble("ancho"),
                                rs.getDouble("alto"),
                                rs.getString("material")
                        );
                    }else{
                        return new Libro(
                                rs.getString("codigo"),
                                rs.getString("descripcion"),
                                rs.getInt("cantidad"),
                                rs.getDate("fecha_ingreso").toLocalDate(),
                                rs.getString("estado"),
                                cliente,
                                rs.getInt("paginas"),
                                rs.getString("encuadernacion"),
                                rs.getBoolean("laminado")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el pedido.", e);
        }

        return null;
    }

    // metodo para editar datos: el codigo no se modifica
    public boolean editar(Pedido pedido) {

        String query = "UPDATE pedido SET descripcion=?, cantidad=?, estado=? WHERE codigo=?";

        try(Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(query)){

            ps.setString(1, pedido.getDescripcion());
            ps.setInt(2, pedido.getCantidad());
            ps.setString(3, pedido.getEstado());
            ps.setString(4, pedido.getCodigo());

            int filas = ps.executeUpdate();

            return filas > 0;

        }catch (SQLException e){
            throw new PersistenciaException("Error al modificar un pedido.", e);
        }

    }

    // metodo para eliminar datos
    public boolean eliminar(String codigo) {

        String query = "DELETE FROM pedido WHERE codigo=?";

        try(Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(query)){

            ps.setString(1, codigo);

            int filas = ps.executeUpdate();

            return filas > 0;

        }catch (SQLException e){
            throw new PersistenciaException("Error al eliminar un pedido.", e);
        }

    }

}
