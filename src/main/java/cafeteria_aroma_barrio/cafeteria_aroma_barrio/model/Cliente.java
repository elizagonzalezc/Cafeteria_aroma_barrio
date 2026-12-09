package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.ClienteInvalidoException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class Cliente {

    private static final Pattern PATRON_RUT =
            Pattern.compile("^[0-9]{7,8}-[0-9Kk]$");

    private static final Pattern PATRON_TELEFONO =
            Pattern.compile("^[0-9]{9}$");

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Long idCliente;
    private String rut;
    private String nombre;
    private String telefono;
    private String correo;

    private final List<Pedido> pedidos;

    private int cantidadPedidosRegistrados;

    public Cliente(
            String rut,
            String nombre,
            String telefono,
            String correo) {

        this.pedidos = new ArrayList<>();
        this.cantidadPedidosRegistrados = 0;

        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        if (idCliente != null && idCliente <= 0) {
            throw new ClienteInvalidoException(
                    "El identificador debe ser mayor a 0");
        }
        this.idCliente = idCliente;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null ||
                !PATRON_RUT.matcher(rut.trim()).matches()) {
            throw new ClienteInvalidoException(
                    "Formato de RUT inválido. Use 12345678-5");
        }

        String rutNormalizado = rut.trim().toUpperCase();

        if (!digitoVerificadorEsValido(rutNormalizado)) {
            throw new ClienteInvalidoException(
                    "El dígito verificador del RUT no es válido");
        }

        this.rut = rutNormalizado;
    }

    public static boolean digitoVerificadorEsValido(String rut) {

        String[] partes = rut.split("-");
        String cuerpo = partes[0];
        char dvIngresado = partes[1].charAt(0);

        int suma = 0;
        int multiplicador = 2;

        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i))
                    * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);

        char dvCalculado = switch (resto) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> Character.forDigit(resto, 10);
        };

        return dvCalculado == dvIngresado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()
                || nombre.trim().length() > 60) {
            throw new ClienteInvalidoException(
                    "El nombre es obligatorio y admite máximo 60 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null ||
                !PATRON_TELEFONO.matcher(telefono.trim()).matches()) {
            throw new ClienteInvalidoException(
                    "El teléfono debe tener 9 dígitos");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null ||
                !PATRON_CORREO.matcher(correo.trim()).matches()) {
            throw new ClienteInvalidoException(
                    "El correo debe ser válido");
        }

        if (correo.trim().length() > 120) {
            throw new ClienteInvalidoException(
                    "El correo admite máximo 120 caracteres");
        }

        this.correo = correo.trim();
    }

    public List<Pedido> getPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    public void agregarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new ClienteInvalidoException(
                    "El pedido no puede ser nulo");
        }

        if (pedido.getCliente() != this) {
            throw new ClienteInvalidoException(
                    "El pedido no pertenece a este cliente");
        }

        if (!pedidos.contains(pedido)) {
            pedidos.add(pedido);
        }
    }

    public void eliminarPedido(Pedido pedido) {
        if (pedido != null) {
            pedidos.remove(pedido);
        }
    }

    public int getCantidadPedidos() {
        return cantidadPedidosRegistrados + pedidos.size();
    }

    public void setCantidadPedidos(int cantidadTotal) {
        if (cantidadTotal < pedidos.size()) {
            throw new ClienteInvalidoException(
                    "La cantidad registrada no puede ser menor "
                            + "que los pedidos cargados en memoria");
        }

        cantidadPedidosRegistrados =
                cantidadTotal - pedidos.size();
    }

    public boolean tieneDescuentoFidelidad() {
        return DescuentoFidelidad.corresponde(
                getCantidadPedidos());
    }

    @Override
    public String toString() {
        return rut + " - " + nombre;
    }
}