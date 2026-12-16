package ec.upse.prestamos.domain.model;

/**
 * Disponibilidad de una unidad de equipo.
 * Una unidad FUERA_DE_SERVICIO no se puede reservar ni entregar.
 */
public enum EstadoEquipo {
    DISPONIBLE,
    FUERA_DE_SERVICIO
}
