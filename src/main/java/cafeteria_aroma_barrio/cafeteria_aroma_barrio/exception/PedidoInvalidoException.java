package cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception;

public class PedidoInvalidoException extends RuntimeException{
    public PedidoInvalidoException (String mensaje){
        super(mensaje);
    }
}
