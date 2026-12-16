package ec.upse.prestamos.adapter.out.persistence;

import ec.upse.prestamos.adapter.out.persistence.entity.EquipoJpaEntity;
import ec.upse.prestamos.adapter.out.persistence.repository.SpringDataEquipoRepository;
import ec.upse.prestamos.application.port.out.EquipoRepository;
import ec.upse.prestamos.domain.model.Equipo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class EquipoRepositoryAdapter implements EquipoRepository {

    private final SpringDataEquipoRepository jpa;

    public EquipoRepositoryAdapter(SpringDataEquipoRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Equipo> listarTodos() {
        return jpa.findAll().stream().map(PersistenceMapper::aDominio).toList();
    }

    @Override
    public Optional<Equipo> porId(Long id) {
        return jpa.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    public Equipo guardar(Equipo equipo) {
        EquipoJpaEntity guardada = jpa.save(PersistenceMapper.aEntidad(equipo));
        return PersistenceMapper.aDominio(guardada);
    }
}
