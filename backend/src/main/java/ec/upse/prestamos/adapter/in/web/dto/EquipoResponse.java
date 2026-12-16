package ec.upse.prestamos.adapter.in.web.dto;

import ec.upse.prestamos.domain.model.Equipo;

public record EquipoResponse(
        Long id,
        String codigo,
        String nombre,
        String categoria,
        String estado) {

    public static EquipoResponse de(Equipo e) {
        return new EquipoResponse(e.id(), e.codigo(), e.nombre(), e.categoria(), e.estado().name());
    }
}
