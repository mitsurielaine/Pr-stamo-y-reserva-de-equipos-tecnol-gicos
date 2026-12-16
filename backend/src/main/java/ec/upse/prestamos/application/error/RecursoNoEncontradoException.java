package ec.upse.prestamos.application.error;

/**
 * El recurso solicitado (equipo, solicitud o usuario) no existe.
 */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
