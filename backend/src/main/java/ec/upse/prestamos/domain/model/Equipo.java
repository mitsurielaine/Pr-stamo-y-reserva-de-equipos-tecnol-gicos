package ec.upse.prestamos.domain.model;

/**
 * Unidad de equipo del catalogo (por ejemplo, una laptop o un proyector concreto).
 * Inmutable: cambiar el estado produce una nueva instancia.
 */
public record Equipo(Long id, String codigo, String nombre, String categoria, EstadoEquipo estado) {

    public boolean estaDisponible() {
        return estado == EstadoEquipo.DISPONIBLE;
    }

    public Equipo conEstado(EstadoEquipo nuevoEstado) {
        return new Equipo(id, codigo, nombre, categoria, nuevoEstado);
    }
}
