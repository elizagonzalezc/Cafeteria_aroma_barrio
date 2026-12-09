package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PedidoLocal extends Pedido {

    private static final BigDecimal PORCENTAJE_SERVICIO =
            new BigDecimal("0.10");

    private static final BigDecimal RECARGO_POR_COMENSAL =
            new BigDecimal("500");

    private int numeroMesa;
    private int cantidadComensales;

    public PedidoLocal(
            String codigoPedido,
            LocalDate fecha,
            BigDecimal montoBase,
            Cliente cliente,
            int numeroMesa,
            int cantidadComensales) {

        super(codigoPedido, fecha, montoBase, cliente);

        setNumeroMesa(numeroMesa);
        setCantidadComensales(cantidadComensales);
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        if (numeroMesa < 1 || numeroMesa > 25) {
            throw new PedidoInvalidoException(
                    "El número de mesa debe estar entre 1 y 25");
        }
        this.numeroMesa = numeroMesa;
    }

    public int getCantidadComensales() {
        return cantidadComensales;
    }

    public void setCantidadComensales(int cantidadComensales) {
        if (cantidadComensales < 1 || cantidadComensales > 8) {
            throw new PedidoInvalidoException(
                    "La cantidad de comensales debe estar entre 1 y 8");
        }
        this.cantidadComensales = cantidadComensales;
    }

    public BigDecimal calcularRecargoServicio() {
        return getMontoBase().multiply(PORCENTAJE_SERVICIO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularRecargoComensales() {
        return RECARGO_POR_COMENSAL.multiply(
                BigDecimal.valueOf(cantidadComensales));
    }

    @Override
    public String getTipoPedido() {
        return "Local";
    }

    @Override
    protected Map<String, BigDecimal> obtenerRecargos() {
        Map<String, BigDecimal> recargos = new LinkedHashMap<>();
        recargos.put("Servicio 10%", calcularRecargoServicio());
        recargos.put("Comensales (" + cantidadComensales + " x $500)",
                calcularRecargoComensales());
        return recargos;
    }

    @Override
    protected List<String> obtenerDetalleTipo() {
        return List.of(
                "Mesa:     " + numeroMesa,
                "Comensales: " + cantidadComensales
        );
    }

    @Override
    public BigDecimal calcularTotalPedido() {
        return DescuentoFidelidad.aplicar(
                calcularSubtotal(),
                getNumeroPedidoCliente()
        );
    }
}