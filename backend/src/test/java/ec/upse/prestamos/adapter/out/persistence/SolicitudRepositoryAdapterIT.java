package ec.upse.prestamos.adapter.out.persistence;

import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.model.Periodo;
import ec.upse.prestamos.domain.model.Solicitud;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Nivel 3 - Adaptadores: integracion real contra un PostgreSQL de prueba aislado
 * (Testcontainers). Verifica que el esquema y el mapeo JPA persistan y
 * reconstruyan correctamente el dominio. Requiere Docker.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Import(SolicitudRepositoryAdapter.class)
class SolicitudRepositoryAdapterIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private SolicitudRepositoryAdapter adapter;

    private Periodo periodo(int diaInicio, int diaFin) {
        return new Periodo(
                LocalDateTime.of(2026, 12, diaInicio, 8, 0),
                LocalDateTime.of(2026, 12, diaFin, 8, 0));
    }

    @Test
    void guarda_y_recupera_conservando_periodo_y_estado() {
        Solicitud guardada = adapter.guardar(Solicitud.nueva(10L, 5L, periodo(20, 22)));

        Solicitud recuperada = adapter.porId(guardada.id()).orElseThrow();

        assertEquals(10L, recuperada.equipoId());
        assertEquals(5L, recuperada.solicitanteId());
        assertEquals(EstadoSolicitud.PENDIENTE, recuperada.estado());
        assertEquals(periodo(20, 22), recuperada.periodo());
    }

    @Test
    void filtra_por_solicitante() {
        adapter.guardar(Solicitud.nueva(1L, 100L, periodo(20, 22)));
        adapter.guardar(Solicitud.nueva(2L, 100L, periodo(23, 25)));
        adapter.guardar(Solicitud.nueva(3L, 200L, periodo(20, 22)));

        List<Solicitud> delSolicitante = adapter.porSolicitante(100L);

        assertEquals(2, delSolicitante.size());
        assertTrue(delSolicitante.stream().allMatch(s -> s.solicitanteId().equals(100L)));
    }

    @Test
    void filtra_por_equipo_y_estados() {
        adapter.guardar(new Solicitud(null, 50L, 1L, periodo(20, 22), EstadoSolicitud.APROBADA));
        adapter.guardar(new Solicitud(null, 50L, 2L, periodo(23, 25), EstadoSolicitud.PENDIENTE));

        List<Solicitud> ocupan = adapter.porEquipoYEstados(50L,
                List.of(EstadoSolicitud.APROBADA, EstadoSolicitud.ENTREGADA));

        assertEquals(1, ocupan.size());
        assertEquals(EstadoSolicitud.APROBADA, ocupan.get(0).estado());
    }
}
