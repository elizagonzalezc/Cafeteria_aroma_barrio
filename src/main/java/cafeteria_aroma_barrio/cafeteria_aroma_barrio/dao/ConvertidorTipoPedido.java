package cafeteria_aroma_barrio.cafeteria_aroma_barrio.dao;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.Pedido;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.PedidoLocal;
import cafeteria_aroma_barrio.cafeteria_aroma_barrio.model.PedidoParaLlevar;

public class ConvertidorTipoPedido {
    public static String convertirABaseDatos(Pedido pedido) {

        if (pedido instanceof PedidoLocal) {
            return "LOCAL";
        }

        if (pedido instanceof PedidoParaLlevar) {
            return "PARA_LLEVAR";
        }

        throw new IllegalArgumentException(
                "Tipo de pedido no reconocido"
        );
    }
}
