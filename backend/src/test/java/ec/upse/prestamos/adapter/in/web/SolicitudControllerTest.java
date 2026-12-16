package ec.upse.prestamos.adapter.in.web;

import ec.upse.prestamos.application.error.OperacionNoPermitidaException;
import ec.upse.prestamos.application.port.in.GestionarSolicitudesUseCase;
import ec.upse.prestamos.domain.model.EstadoSolicitud;
import ec.upse.prestamos.domain.model.Periodo;
import ec.upse.prestamos.domain.model.Solicitud;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Nivel 4 - Web/controladores: con mock-user se comprueba
 *   - 401 cuando el usuario es anonimo,
 *   - 403 cuando el perfil es el equivocado,
 *   - acceso correcto con el perfil adecuado,
 *   - aislamiento: una solicitud ajena devuelve 403.
 * No hay login real, hashing ni persistencia.
 */
@WebMvcTest(SolicitudController.class)
@Import(WebSecurityTestConfig.class)
class SolicitudControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private GestionarSolicitudesUseCase solicitudes;

    private Solicitud ejemplo(Long id, Long solicitanteId, EstadoSolicitud estado) {
        return new Solicitud(id, 1L, solicitanteId,
                new Periodo(LocalDateTime.of(2026, 12, 20, 8, 0), LocalDateTime.of(2026, 12, 22, 8, 0)),
                estado);
    }

    @Test
    @WithAnonymousUser
    void anonimo_recibe_401() throws Exception {
        mvc.perform(get("/api/solicitudes")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "juan", roles = "SOLICITANTE")
    void solicitante_no_puede_listar_todas_recibe_403() throws Exception {
        mvc.perform(get("/api/solicitudes")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "lab1", roles = "LABORATORISTA")
    void laboratorista_puede_listar_todas() throws Exception {
        when(solicitudes.listarTodas()).thenReturn(java.util.List.of());
        mvc.perform(get("/api/solicitudes")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "juan", roles = "SOLICITANTE")
    void solicitante_puede_crear_su_solicitud() throws Exception {
        when(solicitudes.crear(eq("juan"), any(), any())).thenReturn(ejemplo(1L, 1L, EstadoSolicitud.PENDIENTE));

        String body = """
                {"equipoId":1,"inicio":"2026-12-20T08:00:00","fin":"2026-12-22T08:00:00"}
                """;

        mvc.perform(post("/api/solicitudes").contentType("application/json").content(body))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(username = "lab1", roles = "LABORATORISTA")
    void laboratorista_no_puede_crear_solicitud_recibe_403() throws Exception {
        String body = """
                {"equipoId":1,"inicio":"2026-12-20T08:00:00","fin":"2026-12-22T08:00:00"}
                """;

        mvc.perform(post("/api/solicitudes").contentType("application/json").content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "maria", roles = "SOLICITANTE")
    void consultar_una_solicitud_ajena_devuelve_403() throws Exception {
        when(solicitudes.consultarPropia(eq("maria"), eq(99L)))
                .thenThrow(new OperacionNoPermitidaException("La solicitud no pertenece al usuario autenticado"));

        mvc.perform(get("/api/solicitudes/mias/99")).andExpect(status().isForbidden());
    }
}
