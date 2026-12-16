package ec.upse.prestamos.application;

import ec.upse.prestamos.application.fake.InMemoryEquipoRepository;
import ec.upse.prestamos.application.service.CatalogoService;
import ec.upse.prestamos.domain.model.Equipo;
import ec.upse.prestamos.domain.model.EstadoEquipo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Nivel 2 - Caso de uso del catalogo con repositorio en memoria.
 */
class CatalogoServiceTest {

    private InMemoryEquipoRepository equipos;
    private CatalogoService service;

    @BeforeEach
    void preparar() {
        equipos = new InMemoryEquipoRepository();
        service = new CatalogoService(equipos);
    }

    @Test
    void registrar_crea_el_equipo_disponible() {
        Equipo creado = service.registrar("LAP-001", "Laptop", "Laptop");

        assertEquals(EstadoEquipo.DISPONIBLE, creado.estado());
        assertEquals(1, service.listar().size());
    }

    @Test
    void cambiar_estado_pone_la_unidad_fuera_de_servicio() {
        Equipo creado = service.registrar("PRO-001", "Proyector", "Proyector");

        Equipo actualizado = service.cambiarEstado(creado.id(), EstadoEquipo.FUERA_DE_SERVICIO);

        assertEquals(EstadoEquipo.FUERA_DE_SERVICIO, actualizado.estado());
    }
}
