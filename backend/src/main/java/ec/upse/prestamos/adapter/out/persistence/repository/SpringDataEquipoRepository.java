package ec.upse.prestamos.adapter.out.persistence.repository;

import ec.upse.prestamos.adapter.out.persistence.entity.EquipoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataEquipoRepository extends JpaRepository<EquipoJpaEntity, Long> {
    Optional<EquipoJpaEntity> findByCodigo(String codigo);
}
