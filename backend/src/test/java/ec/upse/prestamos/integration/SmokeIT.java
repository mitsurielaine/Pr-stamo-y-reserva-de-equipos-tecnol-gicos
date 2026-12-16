package ec.upse.prestamos.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Nivel 6 - Smoke integrado: comprueba GET /api/health y recorre el ciclo
 * completo reserva -> aprobacion -> entrega -> devolucion usando login real,
 * CSRF y PostgreSQL de prueba. Requiere Docker.
 */
class SmokeIT extends IntegracionPostgresBase {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void health_responde_up() throws Exception {
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void ciclo_completo_reserva_aprobacion_entrega_devolucion() throws Exception {
        MockHttpSession sesionLab = login("lab1", "Lab12345");

        // El laboratorista registra una unidad nueva
        MvcResult equipoRes = mvc.perform(post("/api/equipos")
                        .session(sesionLab).with(csrf())
                        .contentType("application/json")
                        .content("{\"codigo\":\"SMOKE-1\",\"nombre\":\"Laptop smoke\",\"categoria\":\"Laptop\"}"))
                .andExpect(status().isOk())
                .andReturn();
        long equipoId = leer(equipoRes).get("id").asLong();

        // El solicitante crea la solicitud
        MockHttpSession sesionJuan = login("juan", "Juan12345");
        MvcResult solRes = mvc.perform(post("/api/solicitudes")
                        .session(sesionJuan).with(csrf())
                        .contentType("application/json")
                        .content("{\"equipoId\":" + equipoId
                                + ",\"inicio\":\"2027-01-10T08:00:00\",\"fin\":\"2027-01-12T08:00:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn();
        long solicitudId = leer(solRes).get("id").asLong();

        // El laboratorista aprueba, entrega y registra la devolucion
        mvc.perform(post("/api/solicitudes/" + solicitudId + "/aprobar").session(sesionLab).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADA"));

        mvc.perform(post("/api/solicitudes/" + solicitudId + "/entregar").session(sesionLab).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENTREGADA"));

        MvcResult devuelta = mvc.perform(post("/api/solicitudes/" + solicitudId + "/devolver")
                        .session(sesionLab).with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals("DEVUELTA", leer(devuelta).get("estado").asText());
    }

    private MockHttpSession login(String usuario, String password) throws Exception {
        MvcResult res = mvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"username\":\"" + usuario + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) res.getRequest().getSession(false);
    }

    private JsonNode leer(MvcResult res) throws Exception {
        return json.readTree(res.getResponse().getContentAsString());
    }
}
