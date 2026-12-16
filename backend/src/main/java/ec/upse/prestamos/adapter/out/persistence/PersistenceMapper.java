package ec.upse.prestamos.adapter.out.persistence;

import ec.upse.prestamos.adapter.out.persistence.entity.EquipoJpaEntity;
import ec.upse.prestamos.adapter.out.persistence.entity.SolicitudJpaEntity;
import ec.upse.prestamos.adapter.out.persistence.entity.UsuarioJpaEntity;
import ec.upse.prestamos.domain.model.Equipo;
import ec.upse.prestamos.domain.model.Periodo;
import ec.upse.prestamos.domain.model.Solicitud;
import ec.upse.prestamos.domain.model.Usuario;

/**
 * Traduce entre entidades JPA (infraestructura) y modelos de dominio (inmutables).
 * Mantiene el dominio libre de anotaciones de persistencia.
 */
final class PersistenceMapper {

    private PersistenceMapper() {
    }

    static Usuario aDominio(UsuarioJpaEntity e) {
        return new Usuario(e.getId(), e.getUsername(), e.getRol());
    }

    static Equipo aDominio(EquipoJpaEntity e) {
        return new Equipo(e.getId(), e.getCodigo(), e.getNombre(), e.getCategoria(), e.getEstado());
    }

    static EquipoJpaEntity aEntidad(Equipo e) {
        return new EquipoJpaEntity(e.id(), e.codigo(), e.nombre(), e.categoria(), e.estado());
    }

    static Solicitud aDominio(SolicitudJpaEntity e) {
        return new Solicitud(
                e.getId(),
                e.getEquipoId(),
                e.getSolicitanteId(),
                new Periodo(e.getInicio(), e.getFin()),
                e.getEstado());
    }

    static SolicitudJpaEntity aEntidad(Solicitud s) {
        return new SolicitudJpaEntity(
                s.id(),
                s.equipoId(),
                s.solicitanteId(),
                s.periodo().inicio(),
                s.periodo().fin(),
                s.estado());
    }
}
