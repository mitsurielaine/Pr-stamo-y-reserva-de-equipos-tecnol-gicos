package ec.upse.prestamos.domain.service;

import ec.upse.prestamos.domain.error.TransicionInvalidaException;
import ec.upse.prestamos.domain.model.AccionSolicitud;
import ec.upse.prestamos.domain.model.EstadoSolicitud;

/**
 * Nucleo funcional: maquina de estados de una solicitud.
 * Funcion pura y determinista; no toca base de datos, HTTP ni transacciones.
 *
 * Flujo valido:
 *   PENDIENTE -> APROBAR  -> APROBADA
 *   PENDIENTE -> RECHAZAR -> RECHAZADA
 *   PENDIENTE -> CANCELAR -> CANCELADA
 *   APROBADA  -> CANCELAR -> CANCELADA   (antes de la entrega)
 *   APROBADA  -> ENTREGAR -> ENTREGADA
 *   ENTREGADA -> DEVOLVER -> DEVUELTA
 * Cualquier otra combinacion es una transicion invalida.
 */
public final class MaquinaEstados {

    private MaquinaEstados() {
    }

    public static EstadoSolicitud siguiente(EstadoSolicitud actual, AccionSolicitud accion) {
        return switch (actual) {
            case PENDIENTE -> switch (accion) {
                case APROBAR -> EstadoSolicitud.APROBADA;
                case RECHAZAR -> EstadoSolicitud.RECHAZADA;
                case CANCELAR -> EstadoSolicitud.CANCELADA;
                default -> throw new TransicionInvalidaException(actual, accion);
            };
            case APROBADA -> switch (accion) {
                case CANCELAR -> EstadoSolicitud.CANCELADA;
                case ENTREGAR -> EstadoSolicitud.ENTREGADA;
                default -> throw new TransicionInvalidaException(actual, accion);
            };
            case ENTREGADA -> switch (accion) {
                case DEVOLVER -> EstadoSolicitud.DEVUELTA;
                default -> throw new TransicionInvalidaException(actual, accion);
            };
            // Estados terminales: no admiten mas acciones
            case RECHAZADA, CANCELADA, DEVUELTA -> throw new TransicionInvalidaException(actual, accion);
        };
    }
}
