package ec.upse.prestamos.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Nivel 5 - Seguridad integrada: login/logout, PasswordEncoder, sesion y CSRF
 * con Spring Security y cuentas sinteticas. Se rechazan mutaciones sin token,
 * se aceptan con token valido, y se comprueba la invalidacion de sesion.
 */
class SeguridadIntegracionIT extends IntegracionPostgresBase {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String LOGIN_LAB = """
            {"username":"lab1","password":"Lab12345"}
            """;

    @Test
    void login_valido_crea_sesion_y_me_devuelve_el_usuario() throws Exception {
        MvcResult login = mvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType("application/json")
                        .content(LOGIN_LAB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("LABORATORISTA"))
                .andReturn();

        MockHttpSession sesion = (MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(get("/api/auth/me").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("lab1"));
    }

    @Test
    void login_con_password_incorrecta_devuelve_401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"username\":\"lab1\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mutacion_sin_token_csrf_es_rechazada() throws Exception {
        mvc.perform(post("/api/equipos")
                        .with(user("lab1").roles("LABORATORISTA"))
                        .contentType("application/json")
                        .content("{\"codigo\":\"X-1\",\"nombre\":\"Equipo\",\"categoria\":\"Otro\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void mutacion_con_token_csrf_valido_es_aceptada() throws Exception {
        mvc.perform(post("/api/equipos")
                        .with(user("lab1").roles("LABORATORISTA"))
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"codigo\":\"X-2\",\"nombre\":\"Equipo\",\"categoria\":\"Otro\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void logout_invalida_la_sesion() throws Exception {
        MvcResult login = mvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType("application/json")
                        .content(LOGIN_LAB))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession sesion = (MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(post("/api/auth/logout").with(csrf()).session(sesion))
                .andExpect(status().isOk());

        // Con la sesion ya invalidada, un endpoint protegido responde 401
        mvc.perform(get("/api/auth/me").session(sesion))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void el_password_encoder_es_adaptativo_bcrypt() {
        String hash = passwordEncoder.encode("Lab12345");
        assertTrue(hash.startsWith("{bcrypt}"), "El hash debe usar BCrypt adaptativo");
        assertTrue(passwordEncoder.matches("Lab12345", hash));
    }
}
