package ec.upse.prestamos.adapter.out.persistence.entity;

import ec.upse.prestamos.domain.model.EstadoSolicitud;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes")
public class SolicitudJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "equipo_id", nullable = false)
    private Long equipoId;

    @Column(name = "solicitante_id", nullable = false)
    private Long solicitanteId;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitud estado;

    protected SolicitudJpaEntity() {
    }

    public SolicitudJpaEntity(Long id, Long equipoId, Long solicitanteId,
                              LocalDateTime inicio, LocalDateTime fin, EstadoSolicitud estado) {
        this.id = id;
        this.equipoId = equipoId;
        this.solicitanteId = solicitanteId;
        this.inicio = inicio;
        this.fin = fin;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public Long getEquipoId() {
        return equipoId;
    }

    public Long getSolicitanteId() {
        return solicitanteId;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }
}
