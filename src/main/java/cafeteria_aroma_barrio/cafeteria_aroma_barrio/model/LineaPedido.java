package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public record LineaPedido(Producto producto, int cantidad) {

    public static final int CANTIDAD_MAXIMA = 20;

    public LineaPedido {
        if (producto == null) {
            throw new PedidoInvalidoException("Debe elegir un producto");
        }
        if (cantidad < 1 || cantidad > CANTIDAD_MAXIMA) {
            throw new PedidoInvalidoException(
                    "La cantidad debe estar entre 1 y " + CANTIDAD_MAXIMA);
        }
    }

    public BigDecimal getSubtotal() {
        return producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }

    public LineaPedido sumarCantidad(int adicional) {
        return new LineaPedido(producto, cantidad + adicional);
    }

    @Override
    public String toString() {
        NumberFormat formato =
                NumberFormat.getIntegerInstance(Locale.of("es", "CL"));
        return cantidad + " x " + producto.getNombre()
                + "   $" + formato.format(getSubtotal());
    }
}