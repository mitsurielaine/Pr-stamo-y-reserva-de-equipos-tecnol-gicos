package ec.upse.prestamos.application.service;

import ec.upse.prestamos.application.error.OperacionNoPermitidaException;
import ec.upse.prestamos.application.error.RecursoNoEncontradoException;
import ec.upse.prestamos.application.port.in.GestionarSolicitudesUseCase;
import ec.upse.prestamos.application.port.out.EquipoRepository;
import ec.upse.prestamos.application.port.out.SolicitudRepository;
import ec.upse.prestamos.application.port.out.UsuarioRepository;
import ec.upse.prestamos.domain.error.ReglaNegocioException;
import ec.upse.prestamos.domain.model.AccionSolicitud;
import ec.upse.prestamos.domain.model.Equipo;
import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.model.Periodo;
import ec.upse.prestamos.domain.model.Solicitud;
import ec.upse.prestamos.domain.model.Usuario;
import ec.upse.prestamos.domain.service.MaquinaEstados;
import ec.upse.prestamos.domain.service.ReglasReserva;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Caso de uso del ciclo de vida de solicitudes.
 *
 * Shell imperativo: resuelve identidad, carga datos, persiste y coordina la
 * transaccion. Las decisiones (que transicion es valida, si hay traslape, si el
 * solicitante esta bloqueado) las toma el nucleo funcional
 * ({@link MaquinaEstados}, {@link ReglasReserva}), que recibe datos ya cargados.
 */
@Service
public class SolicitudService implements GestionarSolicitudesUseCase {

    /** Estados que ocupan la unidad para efectos de traslape. */
    private static final List<EstadoSolicitud> ESTADOS_OCUPAN =
            List.of(EstadoSolicitud.APROBADA, EstadoSolicitud.ENTREGADA);

    private final SolicitudRepository solicitudRepository;
    private final EquipoRepository equipoRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock;

    public SolicitudService(SolicitudRepository solicitudRepository,
                            EquipoRepository equipoRepository,
                            UsuarioRepository usuarioRepository,
                            Clock clock) {
        this.solicitudRepository = solicitudRepository;
        this.equipoRepository = equipoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clock = clock;
    }

    // ---------------------- SOLICITANTE ----------------------

    @Override
    @Transactional
    public Solicitud crear(String solicitanteUsername, Long equipoId, Periodo periodo) {
        Usuario solicitante = usuarioAutenticado(solicitanteUsername);

        // Un prestamo entregado, vencido y no devuelto bloquea nuevas solicitudes.
        List<Solicitud> historicas = solicitudRepository.porSolicitante(solicitante.id());
        if (ReglasReserva.solicitanteBloqueado(historicas, ahora())) {
            throw new ReglaNegocioException(
                    "Tiene un prestamo vencido sin devolver; no puede crear nuevas solicitudes");
        }

        Equipo equipo = equipoRepository.porId(equipoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el equipo " + equipoId));

        // Una unidad fuera de servicio no se puede reservar.
        if (!equipo.estaDisponible()) {
            throw new ReglaNegocioException("La unidad " + equipo.codigo() + " esta fuera de servicio");
        }

        Solicitud nueva = Solicitud.nueva(equipoId, solicitante.id(), periodo);
        return solicitudRepository.guardar(nueva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Solicitud> listarPropias(String solicitanteUsername) {
        Usuario solicitante = usuarioAutenticado(solicitanteUsername);
        return solicitudRepository.porSolicitante(solicitante.id());
    }

    @Override
    @Transactional(readOnly = true)
    public Solicitud consultarPropia(String solicitanteUsername, Long solicitudId) {
        Usuario solicitante = usuarioAutenticado(solicitanteUsername);
        Solicitud solicitud = buscar(solicitudId);
        exigirPropiedad(solicitud, solicitante);
        return solicitud;
    }

    @Override
    @Transactional
    public Solicitud cancelarPropia(String solicitanteUsername, Long solicitudId) {
        Usuario solicitante = usuarioAutenticado(solicitanteUsername);
        Solicitud solicitud = buscar(solicitudId);
        exigirPropiedad(solicitud, solicitante);
        return aplicar(solicitud, AccionSolicitud.CANCELAR);
    }

    // ---------------------- LABORATORISTA ----------------------

    @Override
    @Transactional(readOnly = true)
    public List<Solicitud> listarTodas() {
        return solicitudRepository.listarTodas();
    }

    @Override
    @Transactional
    public Solicitud aprobar(Long solicitudId) {
        Solicitud solicitud = buscar(solicitudId);

        // Regla de no traslape: no aprobar periodos que se traslapen para la misma unidad.
        List<Periodo> ocupados = solicitudRepository
                .porEquipoYEstados(solicitud.equipoId(), ESTADOS_OCUPAN).stream()
                .filter(s -> !s.id().equals(solicitud.id()))
                .map(Solicitud::periodo)
                .toList();
        if (ReglasReserva.hayTraslape(solicitud.periodo(), ocupados)) {
            throw new ReglaNegocioException(
                    "El periodo se traslapa con otra reserva aprobada de la misma unidad");
        }

        return aplicar(solicitud, AccionSolicitud.APROBAR);
    }

    @Override
    @Transactional
    public Solicitud rechazar(Long solicitudId) {
        return aplicar(buscar(solicitudId), AccionSolicitud.RECHAZAR);
    }

    @Override
    @Transactional
    public Solicitud entregar(Long solicitudId) {
        Solicitud solicitud = buscar(solicitudId);

        // Una unidad fuera de servicio no se puede entregar.
        Equipo equipo = equipoRepository.porId(solicitud.equipoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el equipo " + solicitud.equipoId()));
        if (!equipo.estaDisponible()) {
            throw new ReglaNegocioException("La unidad " + equipo.codigo() + " esta fuera de servicio");
        }

        return aplicar(solicitud, AccionSolicitud.ENTREGAR);
    }

    @Override
    @Transactional
    public Solicitud devolver(Long solicitudId) {
        return aplicar(buscar(solicitudId), AccionSolicitud.DEVOLVER);
    }

    // ---------------------- apoyo interno ----------------------

    /** Aplica una accion usando la maquina de estados pura y persiste el resultado. */
    private Solicitud aplicar(Solicitud solicitud, AccionSolicitud accion) {
        EstadoSolicitud nuevoEstado = MaquinaEstados.siguiente(solicitud.estado(), accion);
        return solicitudRepository.guardar(solicitud.conEstado(nuevoEstado));
    }

    private Solicitud buscar(Long solicitudId) {
        return solicitudRepository.porId(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la solicitud " + solicitudId));
    }

    private Usuario usuarioAutenticado(String username) {
        return usuarioRepository.porUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + username));
    }

    private void exigirPropiedad(Solicitud solicitud, Usuario solicitante) {
        if (!solicitud.perteneceA(solicitante.id())) {
            throw new OperacionNoPermitidaException("La solicitud no pertenece al usuario autenticado");
        }
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(clock);
    }
}
