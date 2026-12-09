package cafeteria_aroma_barrio.cafeteria_aroma_barrio.repository;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao.PedidoDao;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Pedido;

import java.util.List;
import java.util.Optional;

public class PedidoRepository {

    private final PedidoDao pedidoDao;

    public PedidoRepository(PedidoDao pedidoDao) {
        if (pedidoDao == null) {
            throw new IllegalArgumentException(
                    "El DAO de pedidos no puede ser nulo");
        }

        this.pedidoDao = pedidoDao;
    }

    public void guardar(Pedido pedido) {
        pedidoDao.guardar(pedido);
    }

    public void actualizar(Pedido pedido) {
        pedidoDao.actualizar(pedido);
    }

    public void eliminar(Long id) {
        pedidoDao.eliminar(id);
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoDao.buscarPorId(id);
    }

    public Optional<Pedido> buscarPorCodigo(String codigo) {
        return pedidoDao.buscarPorCodigo(codigo);
    }

    public List<Pedido> listarTodos() {
        return pedidoDao.listarTodos();
    }

    public Optional<String> obtenerUltimoCodigo() {
        return pedidoDao.obtenerUltimoCodigo();
    }
}