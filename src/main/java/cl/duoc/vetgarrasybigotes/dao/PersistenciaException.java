package cl.duoc.vetgarrasybigotes.dao;


public class PersistenciaException extends Exception {

    private static final long SerialVersionUID = 1L;

    public PersistenciaException(String message) {

        super(message);
    }
    public PersistenciaException(String mensaje, Throwable causa){
        super(mensaje, causa
        );
    }
}
