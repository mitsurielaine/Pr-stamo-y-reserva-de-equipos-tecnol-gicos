package ec.upse.prestamos.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Peticion para crear una solicitud. Observe que NO incluye solicitanteId:
 * el propietario se deriva del usuario autenticado en el servidor.
 */
public record CrearSolicitudRequest(
        @NotNull Long equipoId,
        @NotNull LocalDateTime inicio,
        @NotNull LocalDateTime fin) {
}
