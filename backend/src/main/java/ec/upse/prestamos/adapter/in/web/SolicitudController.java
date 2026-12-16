package ec.upse.prestamos.adapter.in.web;

import ec.upse.prestamos.adapter.in.web.dto.CrearSolicitudRequest;
import ec.upse.prestamos.adapter.in.web.dto.SolicitudResponse;
import ec.upse.prestamos.application.port.in.GestionarSolicitudesUseCase;
import ec.upse.prestamos.domain.model.Periodo;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints del ciclo de vida de solicitudes.
 *
 * El nombre del solicitante se toma de {@link Authentication#getName()} (usuario
 * autenticado), nunca del cuerpo de la peticion.
 */
@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

    private final GestionarSolicitudesUseCase solicitudes;

    public SolicitudController(GestionarSolicitudesUseCase solicitudes) {
        this.solicitudes = solicitudes;
    }

    // ---------------------- SOLICITANTE ----------------------

    @PostMapping
    @PreAuthorize("hasRole('SOLICITANTE')")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudResponse crear(@Valid @RequestBody CrearSolicitudRequest req, Authentication auth) {
        Periodo periodo = new Periodo(req.inicio(), req.fin());
        return SolicitudResponse.de(solicitudes.crear(auth.getName(), req.equipoId(), periodo));
    }

    @GetMapping("/mias")
    @PreAuthorize("hasRole('SOLICITANTE')")
    public List<SolicitudResponse> listarPropias(Authentication auth) {
        return solicitudes.listarPropias(auth.getName()).stream().map(SolicitudResponse::de).toList();
    }

    @GetMapping("/mias/{id}")
    @PreAuthorize("hasRole('SOLICITANTE')")
    public SolicitudResponse consultarPropia(@PathVariable Long id, Authentication auth) {
        return SolicitudResponse.de(solicitudes.consultarPropia(auth.getName(), id));
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('SOLICITANTE')")
    public SolicitudResponse cancelar(@PathVariable Long id, Authentication auth) {
        return SolicitudResponse.de(solicitudes.cancelarPropia(auth.getName(), id));
    }

    // ---------------------- LABORATORISTA ----------------------

    @GetMapping
    @PreAuthorize("hasRole('LABORATORISTA')")
    public List<SolicitudResponse> listarTodas() {
        return solicitudes.listarTodas().stream().map(SolicitudResponse::de).toList();
    }

    @PostMapping("/{id}/aprobar")
    @PreAuthorize("hasRole('LABORATORISTA')")
    public SolicitudResponse aprobar(@PathVariable Long id) {
        return SolicitudResponse.de(solicitudes.aprobar(id));
    }

    @PostMapping("/{id}/rechazar")
    @PreAuthorize("hasRole('LABORATORISTA')")
    public SolicitudResponse rechazar(@PathVariable Long id) {
        return SolicitudResponse.de(solicitudes.rechazar(id));
    }

    @PostMapping("/{id}/entregar")
    @PreAuthorize("hasRole('LABORATORISTA')")
    public SolicitudResponse entregar(@PathVariable Long id) {
        return SolicitudResponse.de(solicitudes.entregar(id));
    }

    @PostMapping("/{id}/devolver")
    @PreAuthorize("hasRole('LABORATORISTA')")
    public SolicitudResponse devolver(@PathVariable Long id) {
        return SolicitudResponse.de(solicitudes.devolver(id));
    }
}
