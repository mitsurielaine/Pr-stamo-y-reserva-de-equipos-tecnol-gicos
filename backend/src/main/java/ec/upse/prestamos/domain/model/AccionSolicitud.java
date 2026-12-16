package ec.upse.prestamos.domain.model;

/**
 * Acciones que puede recibir una solicitud para cambiar de estado.
 */
public enum AccionSolicitud {
    APROBAR,
    RECHAZAR,
    CANCELAR,
    ENTREGAR,
    DEVOLVER
}
