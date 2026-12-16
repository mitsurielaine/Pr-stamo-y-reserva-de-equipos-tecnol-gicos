package ec.upse.prestamos.adapter.out.persistence;

import ec.upse.prestamos.adapter.out.persistence.entity.SolicitudJpaEntity;
import ec.upse.prestamos.adapter.out.persistence.repository.SpringDataSolicitudRepository;
import ec.upse.prestamos.application.port.out.SolicitudRepository;
import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.model.Solicitud;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
public class SolicitudRepositoryAdapter implements SolicitudRepository {

    private final SpringDataSolicitudRepository jpa;

    public SolicitudRepositoryAdapter(SpringDataSolicitudRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Solicitud guardar(Solicitud solicitud) {
        SolicitudJpaEntity guardada = jpa.save(PersistenceMapper.aEntidad(solicitud));
        return PersistenceMapper.aDominio(guardada);
    }

    @Override
    public Optional<Solicitud> porId(Long id) {
        return jpa.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    public List<Solicitud> listarTodas() {
        return jpa.findAll().stream().map(PersistenceMapper::aDominio).toList();
    }

    @Override
    public List<Solicitud> porSolicitante(Long solicitanteId) {
        return jpa.findBySolicitanteId(solicitanteId).stream().map(PersistenceMapper::aDominio).toList();
    }

    @Override
    public List<Solicitud> porEquipoYEstados(Long equipoId, Collection<EstadoSolicitud> estados) {
        return jpa.findByEquipoIdAndEstadoIn(equipoId, estados).stream()
                .map(PersistenceMapper::aDominio)
                .toList();
    }
}
