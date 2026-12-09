package cafeteria_aroma_barrio.cafeteria_aroma_barrio.service;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.RegistroHistorial;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.repository.HistorialEstadoPedidoRepository;

import java.util.List;

public class HistorialEstadoPedidoService {

    private final HistorialEstadoPedidoRepository historialRepository;

    public HistorialEstadoPedidoService(
            HistorialEstadoPedidoRepository historialRepository) {

        if (historialRepository == null) {
            throw new IllegalArgumentException(
                    "El repositorio de historial no puede ser nulo");
        }

        this.historialRepository = historialRepository;
    }

    public List<RegistroHistorial> listarPorPedido(Long idPedido) {
        if (idPedido == null || idPedido <= 0) {
            throw new PedidoInvalidoException(
                    "El identificador del pedido debe ser mayor a cero");
        }

        return historialRepository.listarPorPedido(idPedido);
    }
}