package cafeteria_aroma_barrio.cafeteria_aroma_barrio.controller;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Cliente;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.LineaPedido;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Pedido;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.PedidoLocal;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.PedidoParaLlevar;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Producto;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.RegistroHistorial;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.TipoEmpaque;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.service.ClienteService;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.service.HistorialEstadoPedidoService;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.service.PedidoService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class PedidoController {

    private static final String TIPO_LOCAL = "Local";
    private static final String TIPO_LLEVAR = "Para llevar";

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");


    @FXML private ComboBox<Cliente> clienteCombo;
    @FXML private ComboBox<String> tipoCombo;
    @FXML private DatePicker fechaPicker;
    @FXML private Label codigoLabel;
    @FXML private Label totalLabel;

    @FXML private HBox panelLocal;
    @FXML private TextField mesaField;
    @FXML private TextField comensalesField;

    @FXML private HBox panelLlevar;
    @FXML private ComboBox<TipoEmpaque> empaqueCombo;
    @FXML private TextField tiempoField;

    @FXML private ComboBox<Producto> productoCombo;
    @FXML private Spinner<Integer> cantidadSpinner;
    @FXML private ListView<LineaPedido> lineasList;
    @FXML private Label montoBaseLabel;


    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colFecha;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colTotal;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TextArea detalleArea;

    private final ObservableList<Pedido> pedidos =
            FXCollections.observableArrayList();

    private final ObservableList<Cliente> clientes =
            FXCollections.observableArrayList();

    private final ObservableList<LineaPedido> lineas =
            FXCollections.observableArrayList();

    private final PedidoService pedidoService;
    private final ClienteService clienteService;
    private final HistorialEstadoPedidoService historialService;

    public PedidoController(
            PedidoService pedidoService,
            ClienteService clienteService,
            HistorialEstadoPedidoService historialService) {

        if (pedidoService == null || clienteService == null
                || historialService == null) {
            throw new IllegalArgumentException(
                    "Los servicios no pueden ser nulos");
        }

        this.pedidoService = pedidoService;
        this.clienteService = clienteService;
        this.historialService = historialService;
    }

    @FXML
    public void initialize() {

        clienteCombo.setItems(clientes);

        tipoCombo.setItems(FXCollections.observableArrayList(
                TIPO_LOCAL, TIPO_LLEVAR));
        tipoCombo.getSelectionModel().select(TIPO_LOCAL);
        tipoCombo.valueProperty().addListener(
                (obs, anterior, nuevo) -> actualizarPanelesTipo());

        empaqueCombo.setItems(FXCollections.observableArrayList(
                TipoEmpaque.values()));
        empaqueCombo.getSelectionModel().select(TipoEmpaque.ESTANDAR);

        fechaPicker.setValue(LocalDate.now());

        productoCombo.setItems(FXCollections.observableArrayList(
                Producto.values()));
        lineasList.setItems(lineas);
        lineas.addListener((javafx.collections.ListChangeListener<LineaPedido>)
                cambio -> actualizarMontoBase());

        configurarTabla();
        actualizarPanelesTipo();

        recargarClientes();
        cargarPedidos();
    }

    private void configurarTabla() {

        colCodigo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCodigoPedido()));

        colFecha.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getFecha().format(FORMATO_FECHA)));

        colCliente.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getCliente().getNombre()));

        colTipo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getTipoPedido()));

        colTotal.setCellValueFactory(c ->
                new SimpleStringProperty(
                        formatearPesos(c.getValue().calcularTotalPedido())));

        colEstado.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getEstado().getDescripcion()));

        tablaPedidos.setItems(pedidos);
    }


    private void actualizarPanelesTipo() {
        boolean esLocal = TIPO_LOCAL.equals(tipoCombo.getValue());

        panelLocal.setVisible(esLocal);
        panelLocal.setManaged(esLocal);

        panelLlevar.setVisible(!esLocal);
        panelLlevar.setManaged(!esLocal);

        totalLabel.setText("Total: -");
    }

    public void recargarClientes() {
        try {
            Long seleccionado = clienteCombo.getValue() == null
                    ? null
                    : clienteCombo.getValue().getIdCliente();

            clientes.setAll(clienteService.listarTodos());

            if (seleccionado != null) {
                clientes.stream()
                        .filter(c -> seleccionado.equals(c.getIdCliente()))
                        .findFirst()
                        .ifPresent(clienteCombo::setValue);
            }

            actualizarCodigoSugerido();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void actualizarCodigoSugerido() {
        codigoLabel.setText(pedidoService.generarSiguienteCodigo());
    }

    @FXML
    public void cargarPedidos() {
        try {
            pedidos.setAll(pedidoService.listarTodos());
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    public void agregarProducto() {
        try {
            Producto producto = productoCombo.getValue();
            int cantidad = cantidadSpinner.getValue();

            for (int i = 0; i < lineas.size(); i++) {
                if (lineas.get(i).producto() == producto) {
                    // Si ya estaba, se suma la cantidad.
                    lineas.set(i, lineas.get(i).sumarCantidad(cantidad));
                    return;
                }
            }

            lineas.add(new LineaPedido(producto, cantidad));

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    public void quitarProducto() {
        LineaPedido seleccionada =
                lineasList.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarMensaje(Alert.AlertType.WARNING,
                    "Selecciona un producto",
                    "Debes seleccionar un producto de la lista.");
            return;
        }

        lineas.remove(seleccionada);
    }

    private BigDecimal calcularMontoBase() {
        BigDecimal suma = BigDecimal.ZERO;
        for (LineaPedido linea : lineas) {
            suma = suma.add(linea.getSubtotal());
        }
        return suma;
    }

    private void actualizarMontoBase() {
        montoBaseLabel.setText("Monto base: "
                + formatearPesos(calcularMontoBase()));
        totalLabel.setText("Total: -");
    }

    @FXML
    public void calcularTotal() {
        try {
            Pedido pedido = crearPedidoDesdeFormulario(codigoLabel.getText());

            totalLabel.setText("Total: "
                    + formatearPesos(pedido.calcularTotalPedido())
                    + (pedido.tieneDescuentoFidelidad()
                    ? "  (incluye 10% fidelidad)" : ""));

            detalleArea.setText(pedido.generarTicketDetalle());

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    public void guardarPedido() {
        try {
            String codigo = pedidoService.generarSiguienteCodigo();
            Pedido pedido = crearPedidoDesdeFormulario(codigo);

            pedidoService.guardar(pedido);

            cargarPedidos();
            seleccionarPedido(pedido.getIdPedido());
            detalleArea.setText(pedido.generarTicketDetalle());
            limpiarCamposPedido();
            actualizarCodigoSugerido();

            mostrarMensaje(Alert.AlertType.INFORMATION,
                    "Pedido registrado",
                    "Se registró el pedido " + codigo + " por "
                            + formatearPesos(pedido.calcularTotalPedido()) + ".");

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    public void avanzarEstado() {
        Pedido seleccionado = obtenerPedidoSeleccionado();
        if (seleccionado == null) {
            return;
        }

        try {
            Pedido actualizado =
                    pedidoService.avanzarEstado(seleccionado.getIdPedido());

            cargarPedidos();
            seleccionarPedido(actualizado.getIdPedido());
            mostrarHistorial(actualizado);

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    public void verHistorial() {
        Pedido seleccionado = obtenerPedidoSeleccionado();
        if (seleccionado != null) {
            mostrarHistorial(seleccionado);
        }
    }

    @FXML
    public void generarTicket() {
        Pedido seleccionado = obtenerPedidoSeleccionado();
        if (seleccionado != null) {
            detalleArea.setText(seleccionado.generarTicketDetalle());
        }
    }

    @FXML
    public void limpiarFormulario() {
        clienteCombo.getSelectionModel().clearSelection();
        tipoCombo.getSelectionModel().select(TIPO_LOCAL);
        fechaPicker.setValue(LocalDate.now());
        limpiarCamposPedido();
        detalleArea.clear();
        tablaPedidos.getSelectionModel().clearSelection();
    }

    private void limpiarCamposPedido() {
        lineas.clear();
        productoCombo.getSelectionModel().clearSelection();
        cantidadSpinner.getValueFactory().setValue(1);
        mesaField.clear();
        comensalesField.clear();
        tiempoField.clear();
        empaqueCombo.getSelectionModel().select(TipoEmpaque.ESTANDAR);
        totalLabel.setText("Total: -");
    }

    private void mostrarHistorial(Pedido pedido) {
        try {
            List<RegistroHistorial> historial =
                    historialService.listarPorPedido(pedido.getIdPedido());

            StringBuilder texto = new StringBuilder();
            texto.append("Historial de ")
                    .append(pedido.getCodigoPedido()).append('\n');
            texto.append("Estado actual: ")
                    .append(pedido.getEstado().getDescripcion()).append("\n\n");

            if (historial.isEmpty()) {
                texto.append("Sin registros de historial.");
            }

            for (RegistroHistorial registro : historial) {
                texto.append(registro).append('\n');
            }

            detalleArea.setText(texto.toString());

        } catch (Exception e) {
            mostrarError(e);
        }
    }


    private Pedido crearPedidoDesdeFormulario(String codigo) {

        Cliente cliente = clienteCombo.getValue();
        if (cliente == null) {
            throw new PedidoInvalidoException(
                    "Debe seleccionar un cliente");
        }

        if (lineas.isEmpty()) {
            throw new PedidoInvalidoException(
                    "Agregue al menos un producto al pedido");
        }


        BigDecimal monto = calcularMontoBase();
        LocalDate fecha = fechaPicker.getValue();

        if (TIPO_LOCAL.equals(tipoCombo.getValue())) {
            return new PedidoLocal(
                    codigo, fecha, monto, cliente,
                    leerEntero(mesaField, "La mesa"),
                    leerEntero(comensalesField, "Los comensales"));
        }

        return new PedidoParaLlevar(
                codigo, fecha, monto, cliente,
                empaqueCombo.getValue(),
                leerEntero(tiempoField, "El tiempo de retiro"));
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new PedidoInvalidoException(
                    nombre + " debe ser un número entero");
        }
    }

    private Pedido obtenerPedidoSeleccionado() {
        Pedido seleccionado =
                tablaPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarMensaje(Alert.AlertType.WARNING,
                    "Selecciona un pedido",
                    "Debes seleccionar un pedido de la tabla.");
        }

        return seleccionado;
    }

    private void seleccionarPedido(Long idPedido) {
        pedidos.stream()
                .filter(p -> p.getIdPedido().equals(idPedido))
                .findFirst()
                .ifPresent(p -> tablaPedidos.getSelectionModel().select(p));
    }

    private static String formatearPesos(BigDecimal monto) {
        NumberFormat formato =
                NumberFormat.getIntegerInstance(Locale.of("es", "CL"));
        return "$" + formato.format(monto);
    }

    private void mostrarError(Exception e) {
        mostrarMensaje(Alert.AlertType.ERROR, "Error", describirError(e));
    }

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
            detalle = "No se pudo conectar a MySQL en el puerto 3309. "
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
}