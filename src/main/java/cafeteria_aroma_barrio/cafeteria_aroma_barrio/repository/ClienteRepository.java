package cafeteria_aroma_barrio.cafeteria_aroma_barrio.repository;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao.ClienteDao;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Cliente;

import java.util.List;
import java.util.Optional;

public class ClienteRepository {
    private final ClienteDao clienteDao;

    public ClienteRepository(ClienteDao clienteDao) {
        this.clienteDao = clienteDao;
    }

    public void guardar(Cliente cliente) {
        clienteDao.guardar(cliente);
    }

    public void actualizar(Cliente cliente) {
        clienteDao.actualizar(cliente);
    }

    public void eliminar(Long id) {
        clienteDao.eliminar(id);
    }

    public Optional<Cliente> buscarPorId(Long id) {
        return clienteDao.buscarPorId(id);
    }

    public Optional<Cliente> buscarPorRut(String rut) {
        return clienteDao.buscarPorRut(rut);
    }

    public List<Cliente> listarTodos() {
        return clienteDao.listarTodos();
    }
}
