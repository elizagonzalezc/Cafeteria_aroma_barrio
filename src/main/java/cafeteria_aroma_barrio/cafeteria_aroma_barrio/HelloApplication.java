package cafeteria_aroma_barrio.cafeteria_aroma_barrio;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.controller.ClienteController;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.controller.PedidoController;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao.ClienteDaoImpl;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao.HistorialEstadoPedidoDaoImpl;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao.PedidoDaoImpl;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.database.ConexionDB;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.repository.ClienteRepository;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.repository.HistorialEstadoPedidoRepository;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.repository.PedidoRepository;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.service.ClienteService;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.service.HistorialEstadoPedidoService;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.service.PedidoService;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.sql.SQLException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        try {
            ConexionDB.verificarConexion();
        } catch (SQLException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setGraphic(null);
            alerta.setTitle("Sin conexión a la base de datos");
            alerta.setHeaderText("La aplicación no pudo conectarse a MySQL");
            alerta.setContentText(e.getMessage()
                    + "\n\nRevise que el contenedor cafeteria-mysql esté "
                    + "encendido y que DB_USER y DB_PASSWORD sean correctas.");
            alerta.showAndWait();
            Platform.exit();
            return;
        }

        ClienteService clienteService = new ClienteService(
                new ClienteRepository(new ClienteDaoImpl()));

        PedidoService pedidoService = new PedidoService(
                new PedidoRepository(new PedidoDaoImpl()));

        HistorialEstadoPedidoService historialService =
                new HistorialEstadoPedidoService(
                        new HistorialEstadoPedidoRepository(
                                new HistorialEstadoPedidoDaoImpl()));


        Callback<Class<?>, Object> fabricaControladores = tipo -> {

            if (tipo == ClienteController.class) {
                return new ClienteController(clienteService);
            }

            if (tipo == PedidoController.class) {
                return new PedidoController(
                        pedidoService, clienteService, historialService);
            }

            throw new IllegalArgumentException(
                    "Controlador no registrado: " + tipo.getName());
        };

        Parent vistaClientes = cargarVista(
                "clientes-view.fxml", fabricaControladores).load();

        FXMLLoader loaderPedidos =
                cargarVista("pedidos-view.fxml", fabricaControladores);
        Parent vistaPedidos = loaderPedidos.load();
        PedidoController pedidoController = loaderPedidos.getController();


        Tab tabClientes = new Tab("Clientes", vistaClientes);
        Tab tabPedidos = new Tab("Pedidos", vistaPedidos);
        tabClientes.setClosable(false);
        tabPedidos.setClosable(false);


        tabPedidos.setOnSelectionChanged(evento -> {
            if (tabPedidos.isSelected()) {
                pedidoController.recargarClientes();
            }
        });

        TabPane pestanas = new TabPane(tabClientes, tabPedidos);


        Label titulo = new Label("Cafetería Aroma de Barrio");
        titulo.getStyleClass().add("titulo");

        Label subtitulo = new Label("Gestión de clientes y pedidos");
        subtitulo.getStyleClass().add("subtitulo");

        VBox encabezado = new VBox(4, titulo, subtitulo);
        encabezado.getStyleClass().add("encabezado");

        BorderPane raiz = new BorderPane(pestanas);
        raiz.setTop(encabezado);

        Scene scene = new Scene(raiz, 1180, 760);
        scene.getStylesheets().add(
                HelloApplication.class.getResource("estilos.css")
                        .toExternalForm());

        stage.setTitle("Cafetería Aroma de Barrio");
        stage.setMinWidth(980);
        stage.setMinHeight(660);
        stage.setScene(scene);
        stage.show();
    }

    private FXMLLoader cargarVista(
            String archivo,
            Callback<Class<?>, Object> fabrica) {

        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource(archivo));
        loader.setControllerFactory(fabrica);
        return loader;
    }
}