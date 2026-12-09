package cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.EstadoPedido;

public class ConvertidorEstadoPedido {

    public static String convertirABaseDatos(EstadoPedido estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado del pedido no puede ser nulo");
        }

        return estado.getDescripcion();
    }

    public static EstadoPedido convertirDesdeBaseDatos(String estado) {

        return switch (estado) {
            case "Recibido" -> EstadoPedido.RECIBIDO;
            case "En Preparación" -> EstadoPedido.EN_PREPARACION;
            case "Listo" -> EstadoPedido.LISTO;
            case "Entregado" -> EstadoPedido.ENTREGADO;
            default -> throw new IllegalArgumentException(
                    "Estado de pedido desconocido: " + estado);
        };
    }
}
