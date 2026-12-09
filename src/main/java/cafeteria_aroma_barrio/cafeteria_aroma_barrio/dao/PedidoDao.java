package cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Pedido;

import java.util.List;
import java.util.Optional;

public interface PedidoDao {
    void guardar(Pedido pedido);

    void actualizar(Pedido pedido);

    void eliminar(Long id);

    Optional<Pedido> buscarPorId(Long id);

    Optional<Pedido> buscarPorCodigo(String codigo);

    List<Pedido> listarTodos();

    Optional<String> obtenerUltimoCodigo();
}