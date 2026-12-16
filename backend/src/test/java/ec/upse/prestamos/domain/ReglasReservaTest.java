package ec.upse.prestamos.domain;

import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.model.Periodo;
import ec.upse.prestamos.domain.model.Solicitud;
import ec.upse.prestamos.domain.service.ReglasReserva;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Nivel 1 - Nucleo: reglas de traslape, vencimiento y bloqueo del solicitante.
 */
class ReglasReservaTest {

    private Periodo p(int diaInicio, int diaFin) {
        return new Periodo(
                LocalDateTime.of(2026, 12, diaInicio, 8, 0),
                LocalDateTime.of(2026, 12, diaFin, 8, 0));
    }

    @Test
    void detecta_traslape_contra_periodos_ocupados() {
        List<Periodo> ocupados = List.of(p(10, 12), p(15, 18));
        assertTrue(ReglasReserva.hayTraslape(p(11, 14), ocupados));
    }

    @Test
    void sin_traslape_cuando_los_periodos_son_contiguos() {
        List<Periodo> ocupados = List.of(p(10, 12));
        assertFalse(ReglasReserva.hayTraslape(p(12, 14), ocupados));
    }

    @Test
    void prestamo_entregado_vencido_esta_vencido() {
        Solicitud entregadaVencida = new Solicitud(1L, 1L, 1L, p(1, 5), EstadoSolicitud.ENTREGADA);
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 10, 8, 0);
        assertTrue(ReglasReserva.estaVencida(entregadaVencida, ahora));
    }

    @Test
    void prestamo_entregado_vigente_no_esta_vencido() {
        Solicitud entregadaVigente = new Solicitud(1L, 1L, 1L, p(9, 20), EstadoSolicitud.ENTREGADA);
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 10, 8, 0);
        assertFalse(ReglasReserva.estaVencida(entregadaVigente, ahora));
    }

    @Test
    void solicitante_con_prestamo_vencido_queda_bloqueado() {
        List<Solicitud> historicas = List.of(
                new Solicitud(1L, 1L, 7L, p(1, 5), EstadoSolicitud.ENTREGADA),
                new Solicitud(2L, 2L, 7L, p(1, 2), EstadoSolicitud.DEVUELTA));
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 10, 8, 0);
        assertTrue(ReglasReserva.solicitanteBloqueado(historicas, ahora));
    }

    @Test
    void solicitante_sin_prestamos_vencidos_no_esta_bloqueado() {
        List<Solicitud> historicas = List.of(
                new Solicitud(2L, 2L, 7L, p(1, 2), EstadoSolicitud.DEVUELTA),
                new Solicitud(3L, 3L, 7L, p(20, 25), EstadoSolicitud.APROBADA));
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 10, 8, 0);
        assertFalse(ReglasReserva.solicitanteBloqueado(historicas, ahora));
    }
}
