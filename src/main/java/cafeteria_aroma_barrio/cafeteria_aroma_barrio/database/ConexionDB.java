package cafeteria_aroma_barrio.cafeteria_aroma_barrio.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://127.0.0.1:3309/aroma_barrio"
                    + "?serverTimezone=America/Santiago";

    private ConexionDB() {
    }

    public static Connection obtenerConexion() throws SQLException {

        String url = leerVariable("DB_URL", URL_POR_DEFECTO);
        String usuario = leerVariableObligatoria("DB_USER");
        String password = leerVariableObligatoria("DB_PASSWORD");

        return DriverManager.getConnection(url, usuario, password);
    }

    public static void verificarConexion() throws SQLException {
        try (Connection conexion = obtenerConexion()) {
            if (!conexion.isValid(3)) {
                throw new SQLException(
                        "La conexión con MySQL no respondió");
            }
        }
    }

    private static String leerVariable(String nombre, String porDefecto) {
        String valor = System.getenv(nombre);
        return (valor == null || valor.isBlank()) ? porDefecto : valor;
    }

    private static String leerVariableObligatoria(String nombre)
            throws SQLException {

        String valor = System.getenv(nombre);

        if (valor == null || valor.isBlank()) {
            throw new SQLException(
                    "Falta la variable de entorno " + nombre
                            + ". Configúrala antes de ejecutar.");
        }

        return valor;
    }
}