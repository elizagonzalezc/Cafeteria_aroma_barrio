package cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.database.ConexionDB;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Cliente;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDaoImpl implements ClienteDao {

    private static final String CONSULTA_CLIENTES = """
            SELECT c.*,
                   (SELECT COUNT(*)
                    FROM pedido p
                    WHERE p.id_cliente = c.id_cliente)
                    AS cantidad_pedidos
            FROM cliente c
            """;

    @Override
    public void guardar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo");
        }

        String sql = """
                INSERT INTO cliente (rut, nombre, telefono, correo)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setBigDecimal(3, new BigDecimal(cliente.getTelefono()));
            ps.setString(4, cliente.getCorreo());

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo registrar el cliente");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setIdCliente(rs.getLong(1));
                } else {
                    throw new SQLException(
                            "No se pudo recuperar el ID del cliente");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar cliente", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) {
        if (cliente == null || cliente.getIdCliente() == null) {
            throw new IllegalArgumentException(
                    "El cliente debe tener un identificador");
        }

        String sql = """
                UPDATE cliente
                SET rut = ?, nombre = ?, telefono = ?, correo = ?
                WHERE id_cliente = ?
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setBigDecimal(3, new BigDecimal(cliente.getTelefono()));
            ps.setString(4, cliente.getCorreo());
            ps.setLong(5, cliente.getIdCliente());

            if (ps.executeUpdate() == 0) {
                throw new RuntimeException("Cliente no encontrado");
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar datos del cliente", e);
        }
    }

    @Override
    public void eliminar(Long id) {
        String sql = """
                DELETE FROM cliente
                WHERE id_cliente = ?
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new RuntimeException("Cliente no encontrado");
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al eliminar cliente. Puede tener pedidos asociados",
                    e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getBigDecimal("telefono").toPlainString(),
                rs.getString("correo")
        );

        cliente.setIdCliente(rs.getLong("id_cliente"));
        cliente.setCantidadPedidos(rs.getInt("cantidad_pedidos"));

        return cliente;
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        String sql = CONSULTA_CLIENTES + """
                WHERE c.id_cliente = ?
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar cliente por ID", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) {
        String sql = CONSULTA_CLIENTES + """
                WHERE c.rut = ?
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar cliente por RUT", e);
        }
    }

    @Override
    public List<Cliente> listarTodos() {
        String sql = CONSULTA_CLIENTES + """
                ORDER BY c.id_cliente
                """;

        List<Cliente> clientes = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }

            return clientes;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar clientes", e);
        }
    }
}
