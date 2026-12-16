package ec.upse.prestamos.adapter.in.web;

import ec.upse.prestamos.adapter.in.web.dto.CambiarEstadoEquipoRequest;
import ec.upse.prestamos.adapter.in.web.dto.CrearEquipoRequest;
import ec.upse.prestamos.adapter.in.web.dto.EquipoResponse;
import ec.upse.prestamos.application.port.in.GestionarCatalogoUseCase;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/equipos")
public class CatalogoController {

    private final GestionarCatalogoUseCase catalogo;

    public CatalogoController(GestionarCatalogoUseCase catalogo) {
        this.catalogo = catalogo;
    }

    /** Listar el catalogo: cualquier usuario autenticado. */
    @GetMapping
    public List<EquipoResponse> listar() {
        return catalogo.listar().stream().map(EquipoResponse::de).toList();
    }

    /** Registrar una unidad: solo LABORATORISTA. */
    @PostMapping
    @PreAuthorize("hasRole('LABORATORISTA')")
    public EquipoResponse registrar(@Valid @RequestBody CrearEquipoRequest req) {
        return EquipoResponse.de(catalogo.registrar(req.codigo(), req.nombre(), req.categoria()));
    }

    /** Poner una unidad dentro/fuera de servicio: solo LABORATORISTA. */
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('LABORATORISTA')")
    public EquipoResponse cambiarEstado(@PathVariable Long id,
                                        @Valid @RequestBody CambiarEstadoEquipoRequest req) {
        return EquipoResponse.de(catalogo.cambiarEstado(id, req.estado()));
    }
}
