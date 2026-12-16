package ec.upse.prestamos.application.fake;

import ec.upse.prestamos.application.port.out.EquipoRepository;
import ec.upse.prestamos.domain.model.Equipo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryEquipoRepository implements EquipoRepository {

    private final Map<Long, Equipo> datos = new LinkedHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    @Override
    public List<Equipo> listarTodos() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public Optional<Equipo> porId(Long id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public Equipo guardar(Equipo equipo) {
        Long id = equipo.id() != null ? equipo.id() : secuencia.incrementAndGet();
        Equipo guardado = new Equipo(id, equipo.codigo(), equipo.nombre(), equipo.categoria(), equipo.estado());
        datos.put(id, guardado);
        return guardado;
    }
}
