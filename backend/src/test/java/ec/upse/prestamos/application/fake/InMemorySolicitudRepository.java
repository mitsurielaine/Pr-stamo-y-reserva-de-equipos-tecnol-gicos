package ec.upse.prestamos.application.fake;

import ec.upse.prestamos.application.port.out.SolicitudRepository;
import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.model.Solicitud;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repositorio falso en memoria para las pruebas de casos de uso.
 * Los datos viven solo durante el test; no es persistencia PostgreSQL ni duradera.
 */
public class InMemorySolicitudRepository implements SolicitudRepository {

    private final Map<Long, Solicitud> datos = new LinkedHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    @Override
    public Solicitud guardar(Solicitud solicitud) {
        Long id = solicitud.id() != null ? solicitud.id() : secuencia.incrementAndGet();
        Solicitud guardada = new Solicitud(id, solicitud.equipoId(), solicitud.solicitanteId(),
                solicitud.periodo(), solicitud.estado());
        datos.put(id, guardada);
        return guardada;
    }

    @Override
    public Optional<Solicitud> porId(Long id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public List<Solicitud> listarTodas() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public List<Solicitud> porSolicitante(Long solicitanteId) {
        return datos.values().stream().filter(s -> s.solicitanteId().equals(solicitanteId)).toList();
    }

    @Override
    public List<Solicitud> porEquipoYEstados(Long equipoId, Collection<EstadoSolicitud> estados) {
        return datos.values().stream()
                .filter(s -> s.equipoId().equals(equipoId) && estados.contains(s.estado()))
                .toList();
    }
}
