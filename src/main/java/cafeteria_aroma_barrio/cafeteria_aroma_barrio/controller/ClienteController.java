package cafeteria_aroma_barrio.cafeteria_aroma_barrio.controller;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Cliente;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.service.ClienteService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.transformation.FilteredList;
import java.util.Locale;
import java.util.Optional;

public class ClienteController {

    @FXML private TextField rutField;
    @FXML private TextField nombreField;
    @FXML private TextField telefonoField;
    @FXML private TextField correoField;
    @FXML private TextField buscarRutField;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Long> colId;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    private FilteredList<Cliente> clientesFiltrados;

    private final ObservableList<Cliente> clientes =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        clientesFiltrados = new FilteredList<>(clientes, cliente -> true);

        configurarTabla();
        cargarClientes();

        buscarRutField.textProperty().addListener(
                (observable, anterior, nuevo) ->
                        filtrarClientes(nuevo)
        );

        tablaClientes.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        mostrarCliente(seleccionado);
                    }
                });
    }
    private void configurarTabla() {

        colId.setCellValueFactory(
                new PropertyValueFactory<>("idCliente"));

        colRut.setCellValueFactory(
                new PropertyValueFactory<>("rut"));

        colNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre"));

        colTelefono.setCellValueFactory(
                new PropertyValueFactory<>("telefono"));

        colCorreo.setCellValueFactory(
                new PropertyValueFactory<>("correo"));

        tablaClientes.setItems(clientesFiltrados);
    }

    @FXML
    public void guardarCliente() {
        try {
            Cliente cliente = crearClienteDesdeFormulario();

            clienteService.guardar(cliente);

            cargarClientes();
            limpiarFormulario();

            mostrarMensaje(
                    Alert.AlertType.INFORMATION,
                    "Cliente registrado",
                    "El cliente se registró correctamente.");

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    public void actualizarCliente() {
        try {
            Cliente seleccionado =
                    tablaClientes.getSelectionModel().getSelectedItem();

            if (seleccionado == null) {
                mostrarMensaje(
                        Alert.AlertType.WARNING,
                        "Selecciona un cliente",
                        "Debes seleccionar un cliente de la tabla.");
                return;
            }

            Cliente cliente = crearClienteDesdeFormulario();
            cliente.setIdCliente(seleccionado.getIdCliente());

            clienteService.actualizar(cliente);

            cargarClientes();
            limpiarFormulario();

            mostrarMensaje(
                    Alert.AlertType.INFORMATION,
                    "Cliente actualizado",
                    "Los datos se actualizaron correctamente.");

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    public void eliminarCliente() {

        Cliente seleccionado =
                tablaClientes.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarMensaje(
                    Alert.AlertType.WARNING,
                    "Selecciona un cliente",
                    "Debes seleccionar un cliente para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setGraphic(null);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar cliente");
        confirmacion.setContentText(
                "¿Deseas eliminar al cliente "
                        + seleccionado.getNombre() + "?");

        Optional<ButtonType> respuesta =
                confirmacion.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            try {
                clienteService.eliminar(seleccionado.getIdCliente());

                cargarClientes();
                limpiarFormulario();

                mostrarMensaje(
                        Alert.AlertType.INFORMATION,
                        "Cliente eliminado",
                        "El cliente fue eliminado correctamente.");

            } catch (Exception e) {
                mostrarError(e);
            }
        }
    }

    @FXML
    public void buscarCliente() {

        String rut = buscarRutField.getText();

        try {
            if (rut == null || rut.isBlank()) {
                cargarClientes();
                return;
            }

            Optional<Cliente> resultado =
                    clienteService.buscarPorRut(rut.trim());

            clientes.clear();

            resultado.ifPresentOrElse(
                    clientes::add,
                    () -> mostrarMensaje(
                            Alert.AlertType.INFORMATION,
                            "Sin resultados",
                            "No se encontró un cliente con ese RUT.")
            );

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    public void cargarClientes() {
        try {
            clientes.setAll(clienteService.listarTodos());
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    public void limpiarFormulario() {
        rutField.clear();
        nombreField.clear();
        telefonoField.clear();
        correoField.clear();
        buscarRutField.clear();

        tablaClientes.getSelectionModel().clearSelection();
    }

    private Cliente crearClienteDesdeFormulario() {

        return new Cliente(
                rutField.getText(),
                nombreField.getText(),
                telefonoField.getText(),
                correoField.getText()
        );
    }

    private void mostrarCliente(Cliente cliente) {
        rutField.setText(cliente.getRut());
        nombreField.setText(cliente.getNombre());
        telefonoField.setText(cliente.getTelefono());
        correoField.setText(cliente.getCorreo());
    }

    private void mostrarError(Exception e) {
        mostrarMensaje(Alert.AlertType.ERROR, "Error", describirError(e));
    }

    /** Mensaje del error más su causa de origen, en palabras simples. */
    private String describirError(Throwable error) {

        String mensaje = error.getMessage() != null
                ? error.getMessage()
                : "Ocurrió un error inesperado.";

        Throwable causa = error;
        while (causa.getCause() != null && causa.getCause() != causa) {
            causa = causa.getCause();
        }

        if (causa == error || causa.getMessage() == null) {
            return mensaje;
        }

        String detalle = causa.getMessage();

        if (detalle.contains("Communications link failure")) {
            detalle = "No se pudo conectar a MySQL en localhost:3309. "
                    + "Revise que el contenedor cafeteria-mysql esté encendido.";
        } else if (detalle.contains("Access denied")) {
            detalle = "Usuario o contraseña de MySQL incorrectos. "
                    + "Revise DB_USER y DB_PASSWORD.";
        }

        return mensaje + "\n\nDetalle: " + detalle;
    }

    private void mostrarMensaje(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setGraphic(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void filtrarClientes(String texto) {

        String filtro = texto == null
                ? ""
                : texto.trim().toLowerCase(Locale.ROOT);

        clientesFiltrados.setPredicate(cliente -> {

            if (filtro.isEmpty()) {
                return true;
            }

            return cliente.getRut().toLowerCase(Locale.ROOT)
                    .contains(filtro)
                    || cliente.getNombre()
                    .toLowerCase(Locale.ROOT)
                    .contains(filtro);
        });
    }

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        if (clienteService == null) {
            throw new IllegalArgumentException(
                    "El servicio de clientes no puede ser nulo");
        }

        this.clienteService = clienteService;
    }
}