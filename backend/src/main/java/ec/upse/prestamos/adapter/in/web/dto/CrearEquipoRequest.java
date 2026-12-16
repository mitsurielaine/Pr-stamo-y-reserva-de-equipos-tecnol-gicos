package ec.upse.prestamos.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CrearEquipoRequest(
        @NotBlank String codigo,
        @NotBlank String nombre,
        @NotBlank String categoria) {
}
