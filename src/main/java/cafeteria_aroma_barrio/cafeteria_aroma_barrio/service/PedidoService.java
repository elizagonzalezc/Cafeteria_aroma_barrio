package cafeteria_aroma_barrio.cafeteria_aroma_barrio.service;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Pedido;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.repository.PedidoRepository;

import java.util.List;
import java.util.Optional;

public class PedidoService {

    private static final int CODIGO_MAXIMO = 9999;

    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        if (pedidoRepository == null) {
            throw new IllegalArgumentException(
                    "El repositorio de pedidos no puede ser nulo");
        }

        this.pedidoRepository = pedidoRepository;
    }

    public String generarSiguienteCodigo() {

        int ultimoNumero = pedidoRepository.obtenerUltimoCodigo()
                .map(codigo -> Integer.parseInt(codigo.substring(4)))
                .orElse(0);

        int siguiente = ultimoNumero + 1;

        if (siguiente > CODIGO_MAXIMO) {
            throw new PedidoInvalidoException(
                    "Se alcanzó el máximo de códigos PED-9999");
        }

        return String.format("PED-%04d", siguiente);
    }

    public void guardar(Pedido pedido) {
        validarPedido(pedido);

        if (pedido.getIdPedido() != null) {
            throw new PedidoInvalidoException(
                    "El pedido ya fue registrado");
        }

        if (pedidoRepository.buscarPorCodigo(
                pedido.getCodigoPedido()).isPresent()) {
            throw new PedidoInvalidoException(
                    "Ya existe un pedido con el código "
                            + pedido.getCodigoPedido());
        }

        pedidoRepository.guardar(pedido);

        pedido.getCliente().agregarPedido(pedido);
    }

    public void actualizar(Pedido pedido) {
        validarPedido(pedido);

        if (pedido.getIdPedido() == null) {
            throw new PedidoInvalidoException(
                    "El pedido debe tener un identificador");
        }

        pedidoRepository.actualizar(pedido);
    }

    public void eliminar(Long id) {
        validarId(id);
        pedidoRepository.eliminar(id);
    }

    public Optional<Pedido> buscarPorId(Long id) {
        validarId(id);
        return pedidoRepository.buscarPorId(id);
    }

    public Optional<Pedido> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new PedidoInvalidoException(
                    "El código del pedido es obligatorio");
        }

        return pedidoRepository.buscarPorCodigo(
                codigo.trim().toUpperCase());
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.listarTodos();
    }
    public Pedido avanzarEstado(Long idPedido) {
        validarId(idPedido);

        Pedido pedido = pedidoRepository.buscarPorId(idPedido)
                .orElseThrow(() -> new PedidoInvalidoException(
                        "No se encontró el pedido"));

        pedido.avanzarEstado();

        pedidoRepository.actualizar(pedido);

        return pedido;
    }

    private void validarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new PedidoInvalidoException(
                    "El pedido no puede ser nulo");
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new PedidoInvalidoException(
                    "El identificador debe ser mayor a cero");
        }
    }
}