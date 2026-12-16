package ec.upse.prestamos.application;

import ec.upse.prestamos.application.error.OperacionNoPermitidaException;
import ec.upse.prestamos.application.fake.InMemoryEquipoRepository;
import ec.upse.prestamos.application.fake.InMemorySolicitudRepository;
import ec.upse.prestamos.application.fake.InMemoryUsuarioRepository;
import ec.upse.prestamos.application.service.SolicitudService;
import ec.upse.prestamos.domain.error.ReglaNegocioException;
import ec.upse.prestamos.domain.model.Equipo;
import ec.upse.prestamos.domain.model.EstadoEquipo;
import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.model.Periodo;
import ec.upse.prestamos.domain.model.Rol;
import ec.upse.prestamos.domain.model.Solicitud;
import ec.upse.prestamos.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Nivel 2 - Casos de uso: se prueban con repositorios en memoria (fakes) y un
 * reloj fijo. No hay base de datos ni contexto de Spring; los datos viven solo
 * durante el test.
 */
class SolicitudServiceTest {

    // "ahora" fijo: 10 de diciembre de 2026, 08:00 UTC
    private final Clock relojFijo =
            Clock.fixed(Instant.parse("2026-12-10T08:00:00Z"), ZoneOffset.UTC);

    private InMemorySolicitudRepository solicitudes;
    private InMemoryEquipoRepository equipos;
    private InMemoryUsuarioRepository usuarios;
    private SolicitudService service;

    @BeforeEach
    void preparar() {
        solicitudes = new InMemorySolicitudRepository();
        equipos = new InMemoryEquipoRepository();
        usuarios = new InMemoryUsuarioRepository();

        usuarios.agregar(new Usuario(1L, "juan", Rol.SOLICITANTE));
        usuarios.agregar(new Usuario(2L, "maria", Rol.SOLICITANTE));

        equipos.guardar(new Equipo(1L, "LAP-001", "Laptop", "Laptop", EstadoEquipo.DISPONIBLE));
        equipos.guardar(new Equipo(2L, "PRO-002", "Proyector", "Proyector", EstadoEquipo.FUERA_DE_SERVICIO));

        service = new SolicitudService(solicitudes, equipos, usuarios, relojFijo);
    }

    private Periodo periodo(int diaInicio, int diaFin) {
        return new Periodo(
                LocalDateTime.of(2026, 12, diaInicio, 8, 0),
                LocalDateTime.of(2026, 12, diaFin, 8, 0));
    }

    @Test
    void crear_deja_la_solicitud_pendiente_y_con_el_propietario_correcto() {
        Solicitud s = service.crear("juan", 1L, periodo(20, 22));

        assertEquals(EstadoSolicitud.PENDIENTE, s.estado());
        assertEquals(1L, s.solicitanteId());
    }

    @Test
    void no_se_puede_reservar_una_unidad_fuera_de_servicio() {
        assertThrows(ReglaNegocioException.class, () -> service.crear("juan", 2L, periodo(20, 22)));
    }

    @Test
    void un_prestamo_vencido_sin_devolver_bloquea_nuevas_solicitudes() {
        // Prestamo entregado cuyo periodo ya termino antes del "ahora" fijo
        solicitudes.guardar(new Solicitud(null, 1L, 1L, periodo(1, 5), EstadoSolicitud.ENTREGADA));

        assertThrows(ReglaNegocioException.class, () -> service.crear("juan", 1L, periodo(20, 22)));
    }

    @Test
    void el_solicitante_puede_cancelar_su_propia_solicitud_pendiente() {
        Solicitud s = service.crear("juan", 1L, periodo(20, 22));

        Solicitud cancelada = service.cancelarPropia("juan", s.id());

        assertEquals(EstadoSolicitud.CANCELADA, cancelada.estado());
    }

    @Test
    void un_solicitante_no_puede_consultar_la_solicitud_de_otro() {
        Solicitud s = service.crear("juan", 1L, periodo(20, 22));

        assertThrows(OperacionNoPermitidaException.class, () -> service.consultarPropia("maria", s.id()));
    }

    @Test
    void no_se_aprueba_un_periodo_que_se_traslapa_para_la_misma_unidad() {
        Solicitud primera = service.crear("juan", 1L, periodo(20, 24));
        service.aprobar(primera.id());

        Solicitud segunda = service.crear("maria", 1L, periodo(22, 26)); // se cruza con la primera

        assertThrows(ReglaNegocioException.class, () -> service.aprobar(segunda.id()));
    }

    @Test
    void si_aprobar_entregar_devolver_recorren_el_ciclo_completo() {
        Solicitud s = service.crear("juan", 1L, periodo(20, 24));

        assertEquals(EstadoSolicitud.APROBADA, service.aprobar(s.id()).estado());
        assertEquals(EstadoSolicitud.ENTREGADA, service.entregar(s.id()).estado());
        assertEquals(EstadoSolicitud.DEVUELTA, service.devolver(s.id()).estado());
    }

    @Test
    void no_se_puede_entregar_si_la_unidad_quedo_fuera_de_servicio() {
        Solicitud s = service.crear("juan", 1L, periodo(20, 24));
        service.aprobar(s.id());
        equipos.guardar(new Equipo(1L, "LAP-001", "Laptop", "Laptop", EstadoEquipo.FUERA_DE_SERVICIO));

        assertThrows(ReglaNegocioException.class, () -> service.entregar(s.id()));
    }
}
