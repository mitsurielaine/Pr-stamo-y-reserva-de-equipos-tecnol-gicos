package ec.upse.prestamos.application.port.out;

import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.model.Solicitud;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida hacia la persistencia de solicitudes.
 */
public interface SolicitudRepository {

    Solicitud guardar(Solicitud solicitud);

    Optional<Solicitud> porId(Long id);

    List<Solicitud> listarTodas();

    List<Solicitud> porSolicitante(Long solicitanteId);

    /** Solicitudes de una unidad que estan en alguno de los estados dados. */
    List<Solicitud> porEquipoYEstados(Long equipoId, Collection<EstadoSolicitud> estados);
}
