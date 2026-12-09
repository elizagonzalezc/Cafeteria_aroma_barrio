package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.interfaces.ImprimibleTicket;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public abstract class Pedido implements ImprimibleTicket {

    private static final String PATRON_CODIGO = "^PED-[0-9]{4}$";

    private static final BigDecimal MONTO_MINIMO =
            new BigDecimal("1000");

    private static final BigDecimal MONTO_MAXIMO =
            new BigDecimal("200000");

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Long idPedido;
    private final String codigoPedido;
    private LocalDate fecha;
    private BigDecimal montoBase;
    private EstadoPedido estado;
    private final Cliente cliente;
    private int numeroPedidoCliente;

    public Pedido(String codigoPedido,
                  LocalDate fecha,
                  BigDecimal montoBase,
                  Cliente cliente) {

        if (codigoPedido == null ||
                !codigoPedido.trim().matches(PATRON_CODIGO)) {
            throw new PedidoInvalidoException(
                    "El código debe tener el formato PED-0000");
        }

        validarFecha(fecha);
        validarMonto(montoBase);

        if (cliente == null) {
            throw new PedidoInvalidoException(
                    "El pedido debe tener un cliente asociado");
        }

        this.codigoPedido = codigoPedido.trim();
        this.fecha = fecha;
        this.montoBase = montoBase;
        this.estado = EstadoPedido.RECIBIDO;
        this.cliente = cliente;

        this.numeroPedidoCliente = cliente.getCantidadPedidos() + 1;
    }

    private void validarFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new PedidoInvalidoException(
                    "La fecha del pedido es obligatoria");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new PedidoInvalidoException(
                    "La fecha del pedido no puede ser futura");
        }
    }

    private void validarMonto(BigDecimal montoBase) {
        if (montoBase == null ||
                montoBase.compareTo(MONTO_MINIMO) < 0 ||
                montoBase.compareTo(MONTO_MAXIMO) > 0) {
            throw new PedidoInvalidoException(
                    "El monto debe estar entre $1.000 y $200.000");
        }
    }

    public Long getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(Long idPedido) {
        if (idPedido != null && idPedido <= 0) {
            throw new PedidoInvalidoException(
                    "El identificador del pedido debe ser mayor a 0");
        }
        this.idPedido = idPedido;
    }

    public String getCodigoPedido() {
        return codigoPedido;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        validarFecha(fecha);
        this.fecha = fecha;
    }

    public BigDecimal getMontoBase() {
        return montoBase;
    }

    public void setMontoBase(BigDecimal montoBase) {
        validarMonto(montoBase);
        this.montoBase = montoBase;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public int getNumeroPedidoCliente() {
        return numeroPedidoCliente;
    }

    public void setNumeroPedidoCliente(int numeroPedidoCliente) {
        if (numeroPedidoCliente < 1) {
            throw new PedidoInvalidoException(
                    "El número de pedido del cliente debe ser mayor a 0");
        }
        this.numeroPedidoCliente = numeroPedidoCliente;
    }

    public boolean tieneDescuentoFidelidad() {
        return DescuentoFidelidad.corresponde(numeroPedidoCliente);
    }

    public void avanzarEstado() {
        estado = estado.siguiente();
    }

    public void restaurarEstado(EstadoPedido estadoGuardado) {
        if (estadoGuardado == null) {
            throw new PedidoInvalidoException(
                    "El estado no puede ser nulo");
        }
        this.estado = estadoGuardado;
    }

    public BigDecimal calcularSubtotal() {
        BigDecimal subtotal = montoBase;
        for (BigDecimal recargo : obtenerRecargos().values()) {
            subtotal = subtotal.add(recargo);
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularDescuento() {
        return DescuentoFidelidad.calcularDescuento(
                calcularSubtotal(), numeroPedidoCliente);
    }
    public abstract String getTipoPedido();

    protected abstract Map<String, BigDecimal> obtenerRecargos();

    protected abstract List<String> obtenerDetalleTipo();

    public abstract BigDecimal calcularTotalPedido();


    @Override
    public String generarTicketDetalle() {

        StringBuilder ticket = new StringBuilder();

        ticket.append("===== CAFETERÍA AROMA DE BARRIO =====\n");
        ticket.append("Código:   ").append(codigoPedido).append('\n');
        ticket.append("Fecha:    ").append(fecha.format(FORMATO_FECHA)).append('\n');
        ticket.append("Cliente:  ").append(cliente.getNombre())
                .append(" (").append(cliente.getRut()).append(")\n");
        ticket.append("Tipo:     ").append(getTipoPedido()).append('\n');

        for (String linea : obtenerDetalleTipo()) {
            ticket.append(linea).append('\n');
        }

        ticket.append("-------------------------------------\n");
        ticket.append("Monto base:            ")
                .append(formatearPesos(montoBase)).append('\n');

        for (Map.Entry<String, BigDecimal> recargo
                : obtenerRecargos().entrySet()) {
            ticket.append(recargo.getKey()).append(": ")
                    .append(formatearPesos(recargo.getValue())).append('\n');
        }

        ticket.append("Subtotal:              ")
                .append(formatearPesos(calcularSubtotal())).append('\n');

        if (tieneDescuentoFidelidad()) {
            ticket.append("Descuento fidelidad 10%: -")
                    .append(formatearPesos(calcularDescuento())).append('\n');
        } else {
            ticket.append("Descuento fidelidad:   no aplica\n");
        }

        ticket.append("TOTAL:                 ")
                .append(formatearPesos(calcularTotalPedido())).append('\n');
        ticket.append("-------------------------------------\n");
        ticket.append("Estado:   ").append(estado.getDescripcion()).append('\n');

        return ticket.toString();
    }

    protected static String formatearPesos(BigDecimal monto) {
        NumberFormat formato =
                NumberFormat.getIntegerInstance(Locale.of("es", "CL"));
        return "$" + formato.format(monto.setScale(0, RoundingMode.HALF_UP));
    }
}