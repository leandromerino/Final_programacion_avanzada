package excepciones;

public class ProductoDuplicadoException extends Exception {

    public ProductoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}