package ec.upse.prestamos.domain.error;

import ec.upse.prestamos.domain.model.AccionSolicitud;
import ec.upse.prestamos.domain.model.EstadoSolicitud;

/**
 * Se lanza cuando se intenta una transicion de estado no permitida.
 */
public class TransicionInvalidaException extends ReglaNegocioException {
    public TransicionInvalidaException(EstadoSolicitud estado, AccionSolicitud accion) {
        super("Transicion invalida: no se puede aplicar " + accion + " a una solicitud en estado " + estado);
    }
}
