
package cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.database.ConexionDB;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.EstadoPedido;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.RegistroHistorial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class HistorialEstadoPedidoDaoImpl
        implements HistorialEstadoPedidoDao {

    @Override
    public void guardar(Long idPedido, EstadoPedido estado) {

        validarDatos(idPedido, estado);

        String sql = """
                INSERT INTO historial_estado_pedido
                (id_pedido, estado)
                VALUES (?, ?)
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, idPedido);
            ps.setString(
                    2,
                    ConvertidorEstadoPedido.convertirABaseDatos(estado)
            );

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo registrar el historial");
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar historial del pedido: "
                            + e.getMessage(), e);
        }
    }

    @Override
    public List<RegistroHistorial> listarPorPedido(Long idPedido) {

        if (idPedido == null || idPedido <= 0) {
            throw new PedidoInvalidoException(
                    "El ID del pedido debe ser válido");
        }

        String sql = """
                SELECT estado, fecha_hora
                FROM historial_estado_pedido
                WHERE id_pedido = ?
                ORDER BY fecha_hora, id_historial
                """;

        List<RegistroHistorial> historial = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Timestamp fechaHora = rs.getTimestamp("fecha_hora");

                    historial.add(new RegistroHistorial(
                            ConvertidorEstadoPedido.convertirDesdeBaseDatos(
                                    rs.getString("estado")),
                            fechaHora == null
                                    ? null
                                    : fechaHora.toLocalDateTime()
                    ));
                }
            }

            return historial;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar historial del pedido: "
                            + e.getMessage(), e);
        }
    }

    private void validarDatos(Long idPedido, EstadoPedido estado) {

        if (idPedido == null || idPedido <= 0) {
            throw new PedidoInvalidoException(
                    "El ID del pedido debe ser válido");
        }

        if (estado == null) {
            throw new PedidoInvalidoException(
                    "El estado del pedido es obligatorio");
        }
    }
}