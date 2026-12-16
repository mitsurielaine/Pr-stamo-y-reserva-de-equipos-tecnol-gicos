package ec.upse.prestamos.adapter.in.web.dto;

import ec.upse.prestamos.domain.model.EstadoEquipo;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoEquipoRequest(@NotNull EstadoEquipo estado) {
}
