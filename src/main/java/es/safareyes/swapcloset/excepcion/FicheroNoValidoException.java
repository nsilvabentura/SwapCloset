package es.safareyes.swapcloset.excepcion;

public class FicheroNoValidoException extends RuntimeException {
    public FicheroNoValidoException(String mensaje) {
        super(mensaje);
    }
}