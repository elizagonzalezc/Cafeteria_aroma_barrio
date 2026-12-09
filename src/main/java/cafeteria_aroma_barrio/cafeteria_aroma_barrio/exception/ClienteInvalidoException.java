package cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception;

public class ClienteInvalidoException extends RuntimeException{
    public ClienteInvalidoException(String mensaje){
        super(mensaje);
    }
}
