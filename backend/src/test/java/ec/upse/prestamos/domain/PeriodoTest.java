package ec.upse.prestamos.domain;

import ec.upse.prestamos.domain.error.ReglaNegocioException;
import ec.upse.prestamos.domain.model.Periodo;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Nivel 1 - Nucleo: prueba unitaria pura, sin framework de Spring, sin mocks ni DB.
 */
class PeriodoTest {

    private Periodo periodo(int diaInicio, int diaFin) {
        return new Periodo(
                LocalDateTime.of(2026, 12, diaInicio, 8, 0),
                LocalDateTime.of(2026, 12, diaFin, 8, 0));
    }

    @Test
    void rechaza_periodo_con_inicio_despues_del_fin() {
        assertThrows(ReglaNegocioException.class, () -> periodo(10, 8));
    }

    @Test
    void rechaza_periodo_con_inicio_igual_al_fin() {
        LocalDateTime t = LocalDateTime.of(2026, 12, 10, 8, 0);
        assertThrows(ReglaNegocioException.class, () -> new Periodo(t, t));
    }

    @Test
    void periodos_que_se_cruzan_se_traslapan() {
        assertTrue(periodo(10, 14).seTraslapaCon(periodo(12, 16)));
    }

    @Test
    void un_periodo_contenido_en_otro_se_traslapa() {
        assertTrue(periodo(10, 20).seTraslapaCon(periodo(12, 14)));
    }

    @Test
    void periodos_contiguos_no_se_traslapan() {
        // fin del primero == inicio del segundo -> no hay traslape (intervalo semiabierto)
        assertFalse(periodo(10, 12).seTraslapaCon(periodo(12, 14)));
    }

    @Test
    void periodos_separados_no_se_traslapan() {
        assertFalse(periodo(10, 12).seTraslapaCon(periodo(15, 18)));
    }
}
