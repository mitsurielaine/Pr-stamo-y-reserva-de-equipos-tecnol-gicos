package ec.upse.prestamos.adapter.out.persistence.repository;

import ec.upse.prestamos.adapter.out.persistence.entity.SolicitudJpaEntity;
import ec.upse.prestamos.domain.model.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SpringDataSolicitudRepository extends JpaRepository<SolicitudJpaEntity, Long> {

    List<SolicitudJpaEntity> findBySolicitanteId(Long solicitanteId);

    List<SolicitudJpaEntity> findByEquipoIdAndEstadoIn(Long equipoId, Collection<EstadoSolicitud> estados);
}
