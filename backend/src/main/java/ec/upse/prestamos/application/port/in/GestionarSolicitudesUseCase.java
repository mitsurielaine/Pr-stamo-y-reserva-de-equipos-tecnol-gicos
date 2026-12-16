package ec.upse.prestamos.application.port.in;

import ec.upse.prestamos.domain.model.Periodo;
import ec.upse.prestamos.domain.model.Solicitud;

import java.util.List;

/**
 * Puerto de entrada: ciclo de vida de las solicitudes de prestamo.
 *
 * La identidad del solicitante llega como username derivado del usuario
 * autenticado; el servicio resuelve el id internamente. Nunca se recibe
 * un solicitanteId desde el cliente.
 */
public interface GestionarSolicitudesUseCase {

    // ---- Acciones del SOLICITANTE (sobre sus propias solicitudes) ----

    Solicitud crear(String solicitanteUsername, Long equipoId, Periodo periodo);

    List<Solicitud> listarPropias(String solicitanteUsername);

    Solicitud consultarPropia(String solicitanteUsername, Long solicitudId);

    Solicitud cancelarPropia(String solicitanteUsername, Long solicitudId);

    // ---- Acciones del LABORATORISTA ----

    List<Solicitud> listarTodas();

    Solicitud aprobar(Long solicitudId);

    Solicitud rechazar(Long solicitudId);

    Solicitud entregar(Long solicitudId);

    Solicitud devolver(Long solicitudId);
}
