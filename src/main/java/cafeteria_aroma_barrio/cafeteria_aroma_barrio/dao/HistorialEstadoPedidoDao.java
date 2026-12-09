package cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.EstadoPedido;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.RegistroHistorial;

import java.util.List;

public interface HistorialEstadoPedidoDao {
    void guardar(Long idPedido, EstadoPedido estado);

    List<RegistroHistorial> listarPorPedido(Long idPedido);
}