
package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DescuentoFidelidad {

    private static final int PEDIDOS_MINIMOS = 3;

    private static final BigDecimal PORCENTAJE_DESCUENTO =
            new BigDecimal("0.10");

    private DescuentoFidelidad() {
    }

    public static boolean corresponde(int cantidadPedidos) {

        if (cantidadPedidos < 0) {
            throw new PedidoInvalidoException(
                    "La cantidad de pedidos no puede ser negativa");
        }

        return cantidadPedidos >= PEDIDOS_MINIMOS;
    }

    public static BigDecimal calcularDescuento(
            BigDecimal subtotal,
            int cantidadPedidos) {

        validarSubtotal(subtotal);

        if (!corresponde(cantidadPedidos)) {
            return BigDecimal.ZERO.setScale(2);
        }

        return subtotal.multiply(PORCENTAJE_DESCUENTO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal aplicar(
            BigDecimal subtotal,
            int cantidadPedidos) {

        BigDecimal descuento = calcularDescuento(
                subtotal,
                cantidadPedidos
        );

        return subtotal.subtract(descuento)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal getPorcentajeDescuento() {
        return PORCENTAJE_DESCUENTO;
    }

    private static void validarSubtotal(BigDecimal subtotal) {

        if (subtotal == null || subtotal.signum() < 0) {
            throw new PedidoInvalidoException(
                    "El subtotal no puede ser nulo ni negativo");
        }
    }
}

