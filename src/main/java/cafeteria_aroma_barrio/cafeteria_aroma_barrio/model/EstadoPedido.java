package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;

public enum EstadoPedido {

    RECIBIDO("Recibido"),
    EN_PREPARACION("En Preparación"),
    LISTO("Listo"),
    ENTREGADO("Entregado");

    private final String descripcion;

    EstadoPedido(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean esFinal() {
        return this == ENTREGADO;
    }

    public EstadoPedido siguiente() {
        return switch (this) {
            case RECIBIDO -> EN_PREPARACION;
            case EN_PREPARACION -> LISTO;
            case LISTO -> ENTREGADO;
            case ENTREGADO -> throw new PedidoInvalidoException(
                    "El pedido ya fue entregado y no puede avanzar");
        };
    }

    public boolean puedeCambiarA(EstadoPedido nuevo) {
        return nuevo != null && !esFinal() && siguiente() == nuevo;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}