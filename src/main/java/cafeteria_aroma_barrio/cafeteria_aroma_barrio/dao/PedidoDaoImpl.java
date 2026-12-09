package cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.database.ConexionDB;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Cliente;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.EstadoPedido;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Pedido;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.PedidoLocal;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.PedidoParaLlevar;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.TipoEmpaque;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PedidoDaoImpl implements PedidoDao {

    private static final String CONSULTA_PEDIDOS = """
            SELECT
                p.id_pedido,
                p.codigo_pedido,
                p.fecha,
                p.monto_base,
                p.estado,
                p.tipo_pedido,
                c.id_cliente AS cliente_id,
                c.rut,
                c.nombre,
                c.telefono,
                c.correo,
                pl.numero_mesa,
                pl.cantidad_comensales,
                ppl.tipo_empaque,
                ppl.tiempo_retiro_minutos,
                (SELECT COUNT(*)
                 FROM pedido pc
                 WHERE pc.id_cliente = c.id_cliente
                   AND pc.id_pedido <= p.id_pedido)
                AS cantidad_pedidos
            FROM pedido p
            INNER JOIN cliente c
                ON p.id_cliente = c.id_cliente
            LEFT JOIN pedido_local pl
                ON p.id_pedido = pl.id_pedido
            LEFT JOIN pedido_para_llevar ppl
                ON p.id_pedido = ppl.id_pedido
            """;

    @Override
    public void guardar(Pedido pedido) {

        validarPedido(pedido);

        String sql = """
                INSERT INTO pedido
                (codigo_pedido, fecha, monto_base, estado,
                 tipo_pedido, id_cliente)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                Long idPedido;

                try (PreparedStatement ps = conexion.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, pedido.getCodigoPedido());
                    ps.setDate(2, java.sql.Date.valueOf(pedido.getFecha()));
                    ps.setBigDecimal(3, pedido.getMontoBase());
                    ps.setString(4,
                            ConvertidorEstadoPedido.convertirABaseDatos(
                                    pedido.getEstado()));
                    ps.setString(5,
                            ConvertidorTipoPedido.convertirABaseDatos(pedido));
                    ps.setLong(6, pedido.getCliente().getIdCliente());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo registrar el pedido");
                    }

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "No se pudo obtener el ID del pedido");
                        }

                        idPedido = rs.getLong(1);
                    }
                }

                pedido.setIdPedido(idPedido);

                guardarDetalle(conexion, pedido);

                guardarHistorial(
                        conexion,
                        idPedido,
                        pedido.getEstado()
                );

                conexion.commit();

            } catch (SQLIntegrityConstraintViolationException e) {
                conexion.rollback();
                pedido.setIdPedido(null);
                throw new PedidoInvalidoException(
                        "No se pudo guardar: el código "
                                + pedido.getCodigoPedido()
                                + " ya existe o el cliente no es válido");

            } catch (PedidoInvalidoException e) {
                conexion.rollback();
                pedido.setIdPedido(null);
                throw e;

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                pedido.setIdPedido(null);
                throw new RuntimeException(
                        "Error al guardar el pedido: " + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error de conexión al guardar el pedido", e);
        }
    }

    @Override
    public void actualizar(Pedido pedido) {

        validarPedido(pedido);

        if (pedido.getIdPedido() == null) {
            throw new IllegalArgumentException(
                    "El pedido debe tener un ID para actualizarse");
        }

        String sql = """
                UPDATE pedido
                SET fecha = ?,
                    monto_base = ?,
                    estado = ?,
                    tipo_pedido = ?,
                    id_cliente = ?
                WHERE id_pedido = ?
                """;

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                EstadoPedido estadoAnterior =
                        obtenerEstadoActual(conexion, pedido.getIdPedido());

                if (estadoAnterior == null) {
                    throw new PedidoInvalidoException(
                            "No existe el pedido que se desea actualizar");
                }

                if (estadoAnterior != pedido.getEstado()
                        && !estadoAnterior.puedeCambiarA(pedido.getEstado())) {
                    throw new PedidoInvalidoException(
                            "Cambio de estado no permitido: "
                                    + estadoAnterior + " -> "
                                    + pedido.getEstado());
                }

                try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                    ps.setDate(1,
                            java.sql.Date.valueOf(pedido.getFecha()));
                    ps.setBigDecimal(2, pedido.getMontoBase());
                    ps.setString(3,
                            ConvertidorEstadoPedido.convertirABaseDatos(
                                    pedido.getEstado()));
                    ps.setString(4,
                            ConvertidorTipoPedido.convertirABaseDatos(pedido));
                    ps.setLong(5, pedido.getCliente().getIdCliente());
                    ps.setLong(6, pedido.getIdPedido());

                    ps.executeUpdate();
                }

                actualizarDetalle(conexion, pedido);

                if (estadoAnterior != pedido.getEstado()) {
                    guardarHistorial(
                            conexion,
                            pedido.getIdPedido(),
                            pedido.getEstado()
                    );
                }

                conexion.commit();

            } catch (PedidoInvalidoException e) {
                conexion.rollback();
                throw e;

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw new RuntimeException(
                        "Error al actualizar el pedido: " + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error de conexión al actualizar el pedido", e);
        }
    }

    @Override
    public void eliminar(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID del pedido debe ser válido");
        }

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                eliminarRelacion(conexion,
                        "DELETE FROM historial_estado_pedido WHERE id_pedido = ?",
                        id);

                eliminarRelacion(conexion,
                        "DELETE FROM pedido_local WHERE id_pedido = ?",
                        id);

                eliminarRelacion(conexion,
                        "DELETE FROM pedido_para_llevar WHERE id_pedido = ?",
                        id);

                String sql = """
                        DELETE FROM pedido
                        WHERE id_pedido = ?
                        """;

                try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                    ps.setLong(1, id);

                    if (ps.executeUpdate() != 1) {
                        throw new IllegalArgumentException(
                                "No se encontró el pedido que se desea eliminar");
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw new RuntimeException(
                        "Error al eliminar el pedido: " + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error de conexión al eliminar el pedido", e);
        }
    }

    private void eliminarRelacion(
            Connection conexion,
            String sql,
            Long id
    ) throws SQLException {

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Pedido> buscarPorId(Long id) {

        String sql = CONSULTA_PEDIDOS + """
                WHERE p.id_pedido = ?
                """;

        return buscar(sql, id);
    }

    @Override
    public Optional<Pedido> buscarPorCodigo(String codigo) {

        String sql = CONSULTA_PEDIDOS + """
                WHERE p.codigo_pedido = ?
                """;

        return buscar(sql, codigo);
    }

    @Override
    public List<Pedido> listarTodos() {

        String sql = CONSULTA_PEDIDOS + """
                ORDER BY p.id_pedido
                """;

        List<Pedido> pedidos = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pedidos.add(mapearPedido(rs));
            }

            return pedidos;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar los pedidos", e);
        }
    }

    @Override
    public Optional<String> obtenerUltimoCodigo() {

        String sql = """
                SELECT codigo_pedido
                FROM pedido
                ORDER BY codigo_pedido DESC
                LIMIT 1
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return Optional.of(rs.getString("codigo_pedido"));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al obtener el último código de pedido", e);
        }
    }

    private Optional<Pedido> buscar(String sql, Object parametro) {

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            if (parametro instanceof Long id) {
                ps.setLong(1, id);
            } else {
                ps.setString(1, (String) parametro);
            }

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapearPedido(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar el pedido", e);
        }
    }

    private Pedido mapearPedido(ResultSet rs) throws SQLException {

        BigDecimal telefono = rs.getBigDecimal("telefono");

        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre"),
                telefono.toBigIntegerExact().toString(),
                rs.getString("correo")
        );

        cliente.setIdCliente(rs.getLong("cliente_id"));

        String codigo = rs.getString("codigo_pedido");
        LocalDate fecha = rs.getDate("fecha").toLocalDate();
        BigDecimal monto = rs.getBigDecimal("monto_base");
        String tipo = rs.getString("tipo_pedido");

        Pedido pedido;

        if ("LOCAL".equals(tipo)) {

            pedido = new PedidoLocal(
                    codigo,
                    fecha,
                    monto,
                    cliente,
                    rs.getInt("numero_mesa"),
                    rs.getInt("cantidad_comensales")
            );

        } else if ("PARA_LLEVAR".equals(tipo)) {

            pedido = new PedidoParaLlevar(
                    codigo,
                    fecha,
                    monto,
                    cliente,
                    TipoEmpaque.desdeDescripcion(
                            rs.getString("tipo_empaque")),
                    rs.getInt("tiempo_retiro_minutos")
            );

        } else {
            throw new IllegalArgumentException(
                    "Tipo de pedido desconocido: " + tipo);
        }

        int numeroPedidoCliente = rs.getInt("cantidad_pedidos");

        cliente.setCantidadPedidos(numeroPedidoCliente);
        pedido.setNumeroPedidoCliente(numeroPedidoCliente);

        pedido.setIdPedido(rs.getLong("id_pedido"));

        pedido.restaurarEstado(
                ConvertidorEstadoPedido.convertirDesdeBaseDatos(
                        rs.getString("estado"))
        );

        return pedido;
    }

    private void guardarDetalle(
            Connection conexion,
            Pedido pedido
    ) throws SQLException {

        if (pedido instanceof PedidoLocal local) {

            String sql = """
                    INSERT INTO pedido_local
                    (id_pedido, numero_mesa, cantidad_comensales)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setLong(1, pedido.getIdPedido());
                ps.setInt(2, local.getNumeroMesa());
                ps.setInt(3, local.getCantidadComensales());

                if (ps.executeUpdate() != 1) {
                    throw new SQLException(
                            "No se pudo guardar el detalle del pedido local");
                }
            }

        } else if (pedido instanceof PedidoParaLlevar llevar) {

            String sql = """
                    INSERT INTO pedido_para_llevar
                    (id_pedido, tipo_empaque, tiempo_retiro_minutos)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setLong(1, pedido.getIdPedido());
                ps.setString(2,
                        llevar.getTipoEmpaque().getDescripcion());
                ps.setInt(3, llevar.getTiempoRetiroMinutos());

                if (ps.executeUpdate() != 1) {
                    throw new SQLException(
                            "No se pudo guardar el detalle del pedido para llevar");
                }
            }

        } else {
            throw new IllegalArgumentException(
                    "Tipo de pedido no reconocido");
        }
    }

    private void actualizarDetalle(
            Connection conexion,
            Pedido pedido
    ) throws SQLException {

        eliminarRelacion(conexion,
                "DELETE FROM pedido_local WHERE id_pedido = ?",
                pedido.getIdPedido());

        eliminarRelacion(conexion,
                "DELETE FROM pedido_para_llevar WHERE id_pedido = ?",
                pedido.getIdPedido());

        guardarDetalle(conexion, pedido);
    }

    private EstadoPedido obtenerEstadoActual(
            Connection conexion,
            Long idPedido
    ) throws SQLException {

        String sql = """
                SELECT estado
                FROM pedido
                WHERE id_pedido = ?
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return ConvertidorEstadoPedido.convertirDesdeBaseDatos(
                            rs.getString("estado"));
                }

                return null;
            }
        }
    }

    private void guardarHistorial(
            Connection conexion,
            Long idPedido,
            EstadoPedido estado
    ) throws SQLException {

        String sql = """
                INSERT INTO historial_estado_pedido
                (id_pedido, estado)
                VALUES (?, ?)
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, idPedido);
            ps.setString(2,
                    ConvertidorEstadoPedido.convertirABaseDatos(estado));

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo registrar el historial del pedido");
            }
        }
    }

    private void validarPedido(Pedido pedido) {

        if (pedido == null) {
            throw new PedidoInvalidoException(
                    "El pedido no puede ser nulo");
        }

        if (pedido.getCliente() == null ||
                pedido.getCliente().getIdCliente() == null) {

            throw new PedidoInvalidoException(
                    "El cliente debe estar guardado antes de registrar el pedido");
        }
    }
}