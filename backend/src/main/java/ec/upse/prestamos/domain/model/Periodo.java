package ec.upse.prestamos.domain.model;

import ec.upse.prestamos.domain.error.ReglaNegocioException;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Objeto de valor inmutable que representa un intervalo de reserva [inicio, fin).
 * Es parte del nucleo funcional: no depende de infraestructura y es determinista.
 */
public record Periodo(LocalDateTime inicio, LocalDateTime fin) {

    public Periodo {
        if (inicio == null || fin == null) {
            throw new ReglaNegocioException("El periodo debe tener fecha de inicio y fin");
        }
        if (!inicio.isBefore(fin)) {
            throw new ReglaNegocioException("El inicio del periodo debe ser anterior al fin");
        }
    }

    /**
     * Dos periodos se traslapan si comparten algun instante interior.
     * Periodos contiguos (el fin de uno coincide con el inicio del otro) NO se traslapan,
     * porque el intervalo es semiabierto [inicio, fin).
     */
    public boolean seTraslapaCon(Periodo otro) {
        Objects.requireNonNull(otro, "otro periodo no puede ser nulo");
        return this.inicio.isBefore(otro.fin) && otro.inicio.isBefore(this.fin);
    }

    /** Indica si el periodo ya termino respecto a un instante de referencia. */
    public boolean venceAntesDe(LocalDateTime instante) {
        return this.fin.isBefore(instante);
    }
}
