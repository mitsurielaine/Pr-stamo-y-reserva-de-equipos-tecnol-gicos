package ec.upse.prestamos.domain.model;

/**
 * Estados por los que pasa una solicitud de prestamo.
 * El flujo valido lo define {@link ec.upse.prestamos.domain.service.MaquinaEstados}.
 */
public enum EstadoSolicitud {
    PENDIENTE,
    APROBADA,
    RECHAZADA,
    CANCELADA,
    ENTREGADA,
    DEVUELTA
}
