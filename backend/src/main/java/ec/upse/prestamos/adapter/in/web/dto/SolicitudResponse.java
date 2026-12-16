package ec.upse.prestamos.adapter.in.web.dto;

import ec.upse.prestamos.domain.model.Solicitud;

import java.time.LocalDateTime;

public record SolicitudResponse(
        Long id,
        Long equipoId,
        Long solicitanteId,
        LocalDateTime inicio,
        LocalDateTime fin,
        String estado) {

    public static SolicitudResponse de(Solicitud s) {
        return new SolicitudResponse(
                s.id(),
                s.equipoId(),
                s.solicitanteId(),
                s.periodo().inicio(),
                s.periodo().fin(),
                s.estado().name());
    }
}
