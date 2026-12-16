package ec.upse.prestamos.domain.service;

import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.model.Periodo;
import ec.upse.prestamos.domain.model.Solicitud;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Nucleo funcional: reglas de negocio de la reserva.
 * Todas las funciones son puras y deterministas (reciben los datos ya cargados
 * y devuelven un resultado sin efectos secundarios).
 */
public final class ReglasReserva {

    private ReglasReserva() {
    }

    /**
     * Regla de no traslape: no se puede aprobar un periodo que se traslape con
     * otro ya aprobado/activo para la MISMA unidad. Periodos contiguos no se traslapan.
     *
     * @param nuevo             periodo que se quiere aprobar
     * @param periodosOcupados  periodos de solicitudes ya aprobadas/entregadas de esa unidad
     * @return true si existe traslape (y por tanto NO se puede aprobar)
     */
    public static boolean hayTraslape(Periodo nuevo, List<Periodo> periodosOcupados) {
        return periodosOcupados.stream().anyMatch(nuevo::seTraslapaCon);
    }

    /**
     * Un prestamo esta vencido si fue entregado, su periodo ya termino y todavia
     * no se ha devuelto.
     */
    public static boolean estaVencida(Solicitud solicitud, LocalDateTime ahora) {
        return solicitud.estado() == EstadoSolicitud.ENTREGADA
                && solicitud.periodo().venceAntesDe(ahora);
    }

    /**
     * Un solicitante queda bloqueado para nuevas solicitudes si tiene al menos un
     * prestamo entregado, vencido y no devuelto.
     *
     * @param solicitudesDelSolicitante solicitudes historicas del mismo solicitante
     */
    public static boolean solicitanteBloqueado(List<Solicitud> solicitudesDelSolicitante, LocalDateTime ahora) {
        return solicitudesDelSolicitante.stream().anyMatch(s -> estaVencida(s, ahora));
    }
}
