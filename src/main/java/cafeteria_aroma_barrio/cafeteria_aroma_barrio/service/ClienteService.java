package cafeteria_aroma_barrio.cafeteria_aroma_barrio.service;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.ClienteInvalidoException;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Cliente;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.repository.ClienteRepository;

import java.util.List;
import java.util.Optional;

public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        if (clienteRepository == null) {
            throw new IllegalArgumentException(
                    "El repositorio no puede ser nulo");
        }
        this.clienteRepository = clienteRepository;
    }

    public void guardar(Cliente cliente) {
        validarCliente(cliente);

        if (clienteRepository.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new ClienteInvalidoException(
                    "Ya existe un cliente registrado con ese RUT");
        }

        clienteRepository.guardar(cliente);
    }

    public void actualizar(Cliente cliente) {
        validarCliente(cliente);

        if (cliente.getIdCliente() == null) {
            throw new ClienteInvalidoException(
                    "El cliente debe tener un identificador");
        }

        Optional<Cliente> existente =
                clienteRepository.buscarPorRut(cliente.getRut());

        if (existente.isPresent()
                && !existente.get().getIdCliente().equals(cliente.getIdCliente())) {
            throw new ClienteInvalidoException(
                    "El RUT pertenece a otro cliente");
        }

        clienteRepository.actualizar(cliente);
    }

    public void eliminar(Long id) {
        validarId(id);
        clienteRepository.eliminar(id);
    }

    public Optional<Cliente> buscarPorId(Long id) {
        validarId(id);
        return clienteRepository.buscarPorId(id);
    }

    public Optional<Cliente> buscarPorRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new ClienteInvalidoException(
                    "El RUT es obligatorio");
        }

        return clienteRepository.buscarPorRut(rut.trim());
    }

    public List<Cliente> listarTodos() {
        return clienteRepository.listarTodos();
    }

    private void validarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new ClienteInvalidoException(
                    "El cliente no puede ser nulo");
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new ClienteInvalidoException(
                    "El identificador debe ser mayor a cero");
        }
    }
}