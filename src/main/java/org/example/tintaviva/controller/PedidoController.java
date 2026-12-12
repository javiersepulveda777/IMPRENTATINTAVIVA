package org.example.tintaviva.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.tintaviva.dao.PedidoDAO;
import org.example.tintaviva.bbdd.ValidacionException;
import org.example.tintaviva.model.Afiche;
import org.example.tintaviva.model.Cliente;
import org.example.tintaviva.model.Libro;
import org.example.tintaviva.model.Pedido;
import org.example.tintaviva.model.Pendon;

import java.time.LocalDate;
import java.util.Optional;

public class PedidoController {

    @FXML
    private TextField txtCodigo, txtDescripcion, txtRutCliente, txtNombreCliente,
            txtTelefono, txtCorreo, txtAncho, txtAlto, txtBuscar;

    @FXML
    private ComboBox<String> cmbTipo, cmbEstado, cmbTamano, cmbPapel, cmbMaterial, cmbEncuadernacion;

    @FXML
    private Spinner<Integer> spnCantidad, spnPaginas;

    @FXML
    private CheckBox chkLaminado;

    @FXML
    private Button btnCrear, btnBuscar, btnEditar, btnEliminar;

    @FXML
    private TableView<Pedido> tblPedidos;

    @FXML
    private TableColumn<Pedido, String> colCodigo, colDescripcion, colEstado;

    @FXML
    private TableColumn<Pedido, Integer> colCantidad, colPrecio;

    @FXML
    private TableColumn<Pedido, LocalDate> colFecha;

    @FXML
    private TableColumn<Pedido, Cliente> colCliente;
    @FXML
    private Label lblTotalPedidos, lblSumaPrecios;

    // crear objeto dao
    PedidoDAO dao = new PedidoDAO();

    //initialize
    public void initialize(){

        // cargar los comboBox
        cmbTipo.getItems().addAll("Afiche", "Pendón", "Libro");
        cmbEstado.getItems().addAll("Recibido", "En diseño", "En impresión", "Listo para retiro", "Entregado");
        cmbTamano.getItems().addAll("A3", "A2", "A1");
        cmbPapel.getItems().addAll("Bond", "Couché", "Opalina");
        cmbMaterial.getItems().addAll("Lona", "Vinilo");
        cmbEncuadernacion.getItems().addAll("Corchete", "Anillado", "Tapa dura");

        // configurar los spinner
        spnCantidad.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000));
        spnPaginas.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(8, 400));

        // configurar las columnas de la tabla
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaIngreso"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioTotal"));

        listarPedidos();



        // agregar funcionalidad a los botones
        btnCrear.setOnAction(event -> guardarPedido());
        btnBuscar.setOnAction(event -> buscarPedido());
        btnEditar.setOnAction(event -> editarPedido());
        btnEliminar.setOnAction(event -> eliminarPedido());
    }

    // limpiar la ventana
    public void limpiarVentana(){
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtDescripcion.clear();
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtAncho.clear();
        txtAlto.clear();
        txtBuscar.clear();
        cmbTipo.setValue(null);
        cmbEstado.setValue(null);
        cmbTamano.setValue(null);
        cmbPapel.setValue(null);
        cmbMaterial.setValue(null);
        cmbEncuadernacion.setValue(null);
        spnCantidad.getValueFactory().setValue(1);
        spnPaginas.getValueFactory().setValue(8);
        chkLaminado.setSelected(false);
    }

    // mostrar alerta
    public void mostrarAlerta(String mensaje){
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Administración de pedidos");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // metodo para agregar un pedido
    public void guardarPedido(){

        try {

            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            int cantidad = spnCantidad.getValue();
            String tipo = cmbTipo.getValue();
            String rut = txtRutCliente.getText().trim();
            String nombre = txtNombreCliente.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String correo = txtCorreo.getText().trim();

            // el estado inicial siempre es Recibido
            String estado = "Recibido";

            // validar datos
            if(codigo.isEmpty() || descripcion.isEmpty() || tipo == null
                    || rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty() || correo.isEmpty()){
                mostrarAlerta("Debe llenar todos los campos.");
                return;
            }

            if(descripcion.length() < 3 || descripcion.length() > 60){
                throw new ValidacionException("La descripción debe tener entre 3 y 60 caracteres.");
            }

            if(cantidad < 1 || cantidad > 1000){
                throw new ValidacionException("La cantidad debe estar entre 1 y 1.000 unidades.");
            }

            if(!rut.matches("\\d{7,8}-[0-9Kk]")){
                throw new ValidacionException("El RUT debe tener el formato 12345678-9.");
            }

            if(!dvValido(rut)){
                throw new ValidacionException("El dígito verificador del RUT no es válido.");
            }

            if(nombre.length() < 3 || nombre.length() > 80){
                throw new ValidacionException("El nombre o razón social debe tener entre 3 y 80 caracteres.");
            }

            if(!telefono.matches("\\d{9}")){
                throw new ValidacionException("El teléfono debe tener 9 dígitos.");
            }

            if(!correo.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.cl")){
                throw new ValidacionException("El correo debe tener el formato usuario@dominio.cl.");
            }

            if(!codigo.matches("(AFI|PEN|LIB)-\\d{4}")){
                throw new ValidacionException("El código debe tener el formato AFI-####, PEN-#### o LIB-####.");
            }

            // el prefijo del codigo debe coincidir con el tipo
            String prefijo;

            if(tipo.equals("Afiche")){
                prefijo = "AFI";
            }else if(tipo.equals("Pendón")){
                prefijo = "PEN";
            }else{
                prefijo = "LIB";
            }

            if(!codigo.startsWith(prefijo + "-")){
                throw new ValidacionException("El prefijo del código no corresponde al tipo de pedido.");
            }

            // el codigo no puede repetirse
            if(dao.buscar(codigo) != null){
                throw new ValidacionException("Ya existe un pedido con el código " + codigo + ".");
            }

            // regla R2: maximo 4 pedidos por cliente
            // regla R3: capacidad por tipo sin contar los entregados
            int pedidosCliente = 0;
            int activosTipo = 0;

            for(Pedido p : dao.listar()){
                if(p.getCliente().getRut().equals(rut)){
                    pedidosCliente++;
                }
                if(p.getCodigo().startsWith(prefijo) && !p.getEstado().equals("Entregado")){
                    activosTipo++;
                }
            }

            if(pedidosCliente >= 4){
                throw new ValidacionException("El cliente ya tiene el máximo de 4 pedidos.");
            }

            int maximo;

            if(prefijo.equals("AFI")){
                maximo = 10;
            }else if(prefijo.equals("PEN")){
                maximo = 5;
            }else{
                maximo = 4;
            }

            if(activosTipo >= maximo){
                throw new ValidacionException("Se alcanzó la capacidad máxima de " + maximo + " pedidos activos para este tipo.");
            }

            // crear el cliente y el pedido segun el tipo
            Cliente cliente = new Cliente(rut, nombre, telefono, correo);
            Pedido nuevoPedido;

            if(tipo.equals("Afiche")){

                if(cmbTamano.getValue() == null || cmbPapel.getValue() == null){
                    throw new ValidacionException("Debe seleccionar el tamaño y el tipo de papel.");
                }

                nuevoPedido = new Afiche(codigo, descripcion, cantidad, LocalDate.now(), estado, cliente,
                        cmbTamano.getValue(), cmbPapel.getValue(), chkLaminado.isSelected());

            }else if(tipo.equals("Pendón")){

                double ancho = Double.parseDouble(txtAncho.getText().trim());
                double alto = Double.parseDouble(txtAlto.getText().trim());

                if(ancho < 0.5 || ancho > 3.0){
                    throw new ValidacionException("El ancho debe estar entre 0,5 y 3,0 metros.");
                }

                if(alto < 0.5 || alto > 5.0){
                    throw new ValidacionException("El alto debe estar entre 0,5 y 5,0 metros.");
                }

                if(cmbMaterial.getValue() == null){
                    throw new ValidacionException("Debe seleccionar el material.");
                }

                nuevoPedido = new Pendon(codigo, descripcion, cantidad, LocalDate.now(), estado, cliente,
                        ancho, alto, cmbMaterial.getValue());

            }else{

                if(cmbEncuadernacion.getValue() == null){
                    throw new ValidacionException("Debe seleccionar la encuadernación.");
                }

                nuevoPedido = new Libro(codigo, descripcion, cantidad, LocalDate.now(), estado, cliente,
                        spnPaginas.getValue(), cmbEncuadernacion.getValue(), chkLaminado.isSelected());
            }

            dao.insertar(nuevoPedido);

            mostrarAlerta("Pedido agregado exitosamente!");
            listarPedidos();
            limpiarVentana();

        } catch (ValidacionException e) {
            mostrarAlerta(e.getMessage());
        } catch (NumberFormatException e) {
            mostrarAlerta("El ancho y el alto deben ser un numero valido.");
        } catch (Exception e) {
            mostrarAlerta("Error: " + e.getMessage());
        }

    }

    // metodo listar pedidos
    public void listarPedidos(){
        try {
            ObservableList<Pedido> lista =
                    FXCollections.observableArrayList(dao.listar());

            tblPedidos.setItems(lista);

            int totalPedidos = lista.size();
            int sumaPrecios = 0;

            for(Pedido p : lista){
                sumaPrecios += p.calcularPrecioTotal();
            }

            lblTotalPedidos.setText("Total de pedidos: " + totalPedidos);
            lblSumaPrecios.setText("Suma total: $" + sumaPrecios);

        } catch (Exception e) {
            mostrarAlerta("Error: " + e.getMessage());
        }
    }

    // metodo para buscar un pedido
    public void buscarPedido(){

        String codigoBuscado = txtBuscar.getText().trim();

        // validamos
        if(codigoBuscado.isEmpty()){
            mostrarAlerta("Debe ingresar un código para buscar.");
            return;
        }

        try {

            Pedido pedido = dao.buscar(codigoBuscado);

            if(pedido != null){

                txtCodigo.setText(pedido.getCodigo());
                txtCodigo.setDisable(true);
                txtDescripcion.setText(pedido.getDescripcion());
                spnCantidad.getValueFactory().setValue(pedido.getCantidad());
                cmbEstado.setValue(pedido.getEstado());
                txtRutCliente.setText(pedido.getCliente().getRut());
                txtNombreCliente.setText(pedido.getCliente().getNombre());
                txtTelefono.setText(pedido.getCliente().getTelefono());
                txtCorreo.setText(pedido.getCliente().getCorreo());

                if(pedido instanceof Afiche){
                    Afiche afiche = (Afiche) pedido;
                    cmbTipo.setValue("Afiche");
                    cmbTamano.setValue(afiche.getTamano());
                    cmbPapel.setValue(afiche.getTipoPapel());
                    chkLaminado.setSelected(afiche.isLaminado());
                }else if(pedido instanceof Pendon){
                    Pendon pendon = (Pendon) pedido;
                    cmbTipo.setValue("Pendón");
                    txtAncho.setText(String.valueOf(pendon.getAncho()));
                    txtAlto.setText(String.valueOf(pendon.getAlto()));
                    cmbMaterial.setValue(pendon.getMaterial());
                }else if(pedido instanceof Libro){
                    Libro libro = (Libro) pedido;
                    cmbTipo.setValue("Libro");
                    spnPaginas.getValueFactory().setValue(libro.getPaginas());
                    cmbEncuadernacion.setValue(libro.getEncuadernacion());
                    chkLaminado.setSelected(libro.isLaminado());
                }

                // mostrar solamente los datos del pedido
                ObservableList<Pedido> lista =
                        FXCollections.observableArrayList(pedido);

                tblPedidos.setItems(lista);
                mostrarAlerta("Pedido encontrado exitosamente!");

            }else{
                mostrarAlerta("No se encontro el pedido con el codigo buscado.");
            }

        } catch (Exception e) {
            mostrarAlerta("Error: " + e.getMessage());
        }

    }

    // metodo para editar un pedido (descripcion, cantidad y estado)
    public void editarPedido(){

        try {

            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            int cantidad = spnCantidad.getValue();
            String estado = cmbEstado.getValue();

            // validar datos
            if(codigo.isEmpty() || descripcion.isEmpty() || estado == null){
                mostrarAlerta("Debe llenar todos los campos.");
                return;
            }

            if(descripcion.length() < 3 || descripcion.length() > 60){
                throw new ValidacionException("La descripción debe tener entre 3 y 60 caracteres.");
            }

            if(cantidad < 1 || cantidad > 1000){
                throw new ValidacionException("La cantidad debe estar entre 1 y 1.000 unidades.");
            }

            // buscar el pedido a modificar
            Pedido pedidoModificado = dao.buscar(codigo);

            if(pedidoModificado == null){
                mostrarAlerta("No se encontro el pedido a modificar.");
                return;
            }

            pedidoModificado.setDescripcion(descripcion);
            pedidoModificado.setCantidad(cantidad);
            pedidoModificado.setEstado(estado);

            // modificar del dao
            boolean modificado = dao.editar(pedidoModificado);

            // validar
            if(modificado){
                mostrarAlerta("Pedido modificado exitosamente!");
                listarPedidos();
                limpiarVentana();
            }else{
                mostrarAlerta("No se encontro el pedido a modificar.");
            }

        } catch (ValidacionException e) {
            mostrarAlerta(e.getMessage());
        } catch (Exception e) {
            mostrarAlerta("Error: " + e.getMessage());
        }

    }

    // metodo para eliminar un pedido
    public void eliminarPedido(){

        // pedido desde la tabla
        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();

        String codigo;

        if(pedido != null){
            codigo = pedido.getCodigo();
        }else{
            codigo = txtCodigo.getText().trim();
        }

        // validar
        if(codigo.isEmpty()){
            mostrarAlerta("Debe indicar un codigo para eliminar un pedido.");
            return;
        }

        // Alerta de confirmacion
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Esta seguro de eliminar este pedido?");
        confirmacion.setContentText("Código: " + codigo);

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if(resultado.isEmpty() || resultado.get() != ButtonType.OK){
            return;
        }

        try {
            boolean eliminado = dao.eliminar(codigo);

            if(eliminado){
                mostrarAlerta("Pedido eliminado exitosamente!");
                listarPedidos();
                limpiarVentana();
            }else{
                mostrarAlerta("No existe el pedido con el codigo indicado!");
            }

        } catch (Exception e) {
            mostrarAlerta("Error: " + e.getMessage());
        }

    }

    // verifica el digito verificador del RUT
    private boolean dvValido(String rut){

        String[] partes = rut.split("-");
        String cuerpo = partes[0];

        int suma = 0;
        int factor = 2;

        for(int i = cuerpo.length() - 1; i >= 0; i--){
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor++;
            if(factor > 7){
                factor = 2;
            }
        }

        int resto = 11 - suma % 11;
        String dv;

        if(resto == 11){
            dv = "0";
        }else if(resto == 10){
            dv = "K";
        }else{
            dv = String.valueOf(resto);
        }

        return partes[1].equalsIgnoreCase(dv);
    }

}
