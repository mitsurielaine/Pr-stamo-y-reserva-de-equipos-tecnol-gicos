package ec.upse.prestamos.domain;

import ec.upse.prestamos.domain.error.TransicionInvalidaException;
import ec.upse.prestamos.domain.model.AccionSolicitud;
import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.service.MaquinaEstados;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Nivel 1 - Nucleo: transiciones validas e invalidas de la maquina de estados.
 */
class MaquinaEstadosTest {

    @Test
    void pendiente_puede_aprobarse_rechazarse_o_cancelarse() {
        assertEquals(EstadoSolicitud.APROBADA,
                MaquinaEstados.siguiente(EstadoSolicitud.PENDIENTE, AccionSolicitud.APROBAR));
        assertEquals(EstadoSolicitud.RECHAZADA,
                MaquinaEstados.siguiente(EstadoSolicitud.PENDIENTE, AccionSolicitud.RECHAZAR));
        assertEquals(EstadoSolicitud.CANCELADA,
                MaquinaEstados.siguiente(EstadoSolicitud.PENDIENTE, AccionSolicitud.CANCELAR));
    }

    @Test
    void aprobada_puede_cancelarse_antes_de_la_entrega_o_entregarse() {
        assertEquals(EstadoSolicitud.CANCELADA,
                MaquinaEstados.siguiente(EstadoSolicitud.APROBADA, AccionSolicitud.CANCELAR));
        assertEquals(EstadoSolicitud.ENTREGADA,
                MaquinaEstados.siguiente(EstadoSolicitud.APROBADA, AccionSolicitud.ENTREGAR));
    }

    @Test
    void solo_una_entregada_puede_devolverse() {
        assertEquals(EstadoSolicitud.DEVUELTA,
                MaquinaEstados.siguiente(EstadoSolicitud.ENTREGADA, AccionSolicitud.DEVOLVER));
    }

    @Test
    void no_se_puede_entregar_una_pendiente() {
        assertThrows(TransicionInvalidaException.class,
                () -> MaquinaEstados.siguiente(EstadoSolicitud.PENDIENTE, AccionSolicitud.ENTREGAR));
    }

    @Test
    void no_se_puede_devolver_una_aprobada_no_entregada() {
        assertThrows(TransicionInvalidaException.class,
                () -> MaquinaEstados.siguiente(EstadoSolicitud.APROBADA, AccionSolicitud.DEVOLVER));
    }

    @Test
    void los_estados_terminales_no_admiten_acciones() {
        assertThrows(TransicionInvalidaException.class,
                () -> MaquinaEstados.siguiente(EstadoSolicitud.DEVUELTA, AccionSolicitud.CANCELAR));
        assertThrows(TransicionInvalidaException.class,
                () -> MaquinaEstados.siguiente(EstadoSolicitud.CANCELADA, AccionSolicitud.APROBAR));
        assertThrows(TransicionInvalidaException.class,
                () -> MaquinaEstados.siguiente(EstadoSolicitud.RECHAZADA, AccionSolicitud.APROBAR));
    }
}
