package ec.upse.prestamos.application.service;

import ec.upse.prestamos.application.error.RecursoNoEncontradoException;
import ec.upse.prestamos.application.port.in.GestionarCatalogoUseCase;
import ec.upse.prestamos.application.port.out.EquipoRepository;
import ec.upse.prestamos.domain.model.Equipo;
import ec.upse.prestamos.domain.model.EstadoEquipo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Caso de uso del catalogo. La transaccion y el acceso a datos viven aqui
 * (shell imperativo); las reglas puras sobre el equipo viven en el dominio.
 */
@Service
public class CatalogoService implements GestionarCatalogoUseCase {

    private final EquipoRepository equipoRepository;

    public CatalogoService(EquipoRepository equipoRepository) {
        this.equipoRepository = equipoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipo> listar() {
        return equipoRepository.listarTodos();
    }

    @Override
    @Transactional
    public Equipo registrar(String codigo, String nombre, String categoria) {
        Equipo equipo = new Equipo(null, codigo, nombre, categoria, EstadoEquipo.DISPONIBLE);
        return equipoRepository.guardar(equipo);
    }

    @Override
    @Transactional
    public Equipo cambiarEstado(Long equipoId, EstadoEquipo nuevoEstado) {
        Equipo equipo = equipoRepository.porId(equipoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el equipo " + equipoId));
        return equipoRepository.guardar(equipo.conEstado(nuevoEstado));
    }
}
