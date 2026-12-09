package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PedidoParaLlevar extends Pedido {

    private static final int MINUTOS_RETIRO_EXPRESS = 10;

    private static final BigDecimal RECARGO_EXPRESS =
            new BigDecimal("800");

    private TipoEmpaque tipoEmpaque;
    private int tiempoRetiroMinutos;

    public PedidoParaLlevar(
            String codigoPedido,
            LocalDate fecha,
            BigDecimal montoBase,
            Cliente cliente,
            TipoEmpaque tipoEmpaque,
            int tiempoRetiroMinutos) {

        super(codigoPedido, fecha, montoBase, cliente);

        setTipoEmpaque(tipoEmpaque);
        setTiempoRetiroMinutos(tiempoRetiroMinutos);
    }

    public TipoEmpaque getTipoEmpaque() {
        return tipoEmpaque;
    }

    public void setTipoEmpaque(TipoEmpaque tipoEmpaque) {
        if (tipoEmpaque == null) {
            throw new PedidoInvalidoException(
                    "El tipo de empaque es obligatorio");
        }
        this.tipoEmpaque = tipoEmpaque;
    }

    public int getTiempoRetiroMinutos() {
        return tiempoRetiroMinutos;
    }

    public void setTiempoRetiroMinutos(int tiempoRetiroMinutos) {
        if (tiempoRetiroMinutos < 5 || tiempoRetiroMinutos > 60) {
            throw new PedidoInvalidoException(
                    "El tiempo de retiro debe estar entre 5 y 60 minutos");
        }
        this.tiempoRetiroMinutos = tiempoRetiroMinutos;
    }

    public boolean esRetiroExpress() {
        return tiempoRetiroMinutos <= MINUTOS_RETIRO_EXPRESS;
    }

    @Override
    public String getTipoPedido() {
        return "Para llevar";
    }

    @Override
    protected Map<String, BigDecimal> obtenerRecargos() {
        Map<String, BigDecimal> recargos = new LinkedHashMap<>();
        recargos.put("Empaque " + tipoEmpaque.getDescripcion(),
                tipoEmpaque.getRecargo());
        if (esRetiroExpress()) {
            recargos.put("Retiro express", RECARGO_EXPRESS);
        }
        return recargos;
    }

    @Override
    protected List<String> obtenerDetalleTipo() {
        return List.of(
                "Empaque:  " + tipoEmpaque.getDescripcion(),
                "Retiro:   " + tiempoRetiroMinutos + " minutos"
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