package cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDao {
    void guardar(Cliente cliente);
    Optional<Cliente>buscarPorId(Long id);
    Optional<Cliente>buscarPorRut(String rut);
    List<Cliente> listarTodos();
    void actualizar(Cliente cliente);
    void eliminar(Long id);
}
