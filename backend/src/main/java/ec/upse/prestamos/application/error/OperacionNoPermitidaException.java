package ec.upse.prestamos.application.error;

/**
 * El usuario autenticado no puede operar sobre este recurso
 * (por ejemplo, un solicitante que intenta tocar una solicitud ajena).
 * Se traduce a HTTP 403 en el adaptador web.
 */
public class OperacionNoPermitidaException extends RuntimeException {
    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
