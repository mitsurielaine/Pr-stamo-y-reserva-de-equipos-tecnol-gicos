package ec.upse.prestamos.domain.model;

/**
 * Solicitud de prestamo de una unidad de equipo para un periodo.
 * Es inmutable: aplicar una accion devuelve una nueva solicitud con el estado resultante.
 *
 * @param id             identificador de la solicitud (null si aun no persiste)
 * @param equipoId       unidad solicitada
 * @param solicitanteId  propietario; se deriva del usuario autenticado
 * @param periodo        intervalo de reserva
 * @param estado         estado actual en la maquina de estados
 */
public record Solicitud(Long id, Long equipoId, Long solicitanteId, Periodo periodo, EstadoSolicitud estado) {

    /** Crea una solicitud nueva, siempre en estado PENDIENTE. */
    public static Solicitud nueva(Long equipoId, Long solicitanteId, Periodo periodo) {
        return new Solicitud(null, equipoId, solicitanteId, periodo, EstadoSolicitud.PENDIENTE);
    }

    public Solicitud conEstado(EstadoSolicitud nuevoEstado) {
        return new Solicitud(id, equipoId, solicitanteId, periodo, nuevoEstado);
    }

    public boolean perteneceA(Long usuarioId) {
        return solicitanteId != null && solicitanteId.equals(usuarioId);
    }
}
