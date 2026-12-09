package cafeteria_aroma_barrio.cafeteria_aroma_barrio.repository;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao.HistorialEstadoPedidoDao;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.EstadoPedido;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.RegistroHistorial;

import java.util.List;

public class HistorialEstadoPedidoRepository {

    private final HistorialEstadoPedidoDao historialDao;

    public HistorialEstadoPedidoRepository(
            HistorialEstadoPedidoDao historialDao) {

        if (historialDao == null) {
            throw new IllegalArgumentException(
                    "El DAO no puede ser nulo");
        }

        this.historialDao = historialDao;
    }

    public void guardar(Long idPedido, EstadoPedido estado) {
        historialDao.guardar(idPedido, estado);
    }

    public List<RegistroHistorial> listarPorPedido(Long idPedido) {
        return historialDao.listarPorPedido(idPedido);
    }
}