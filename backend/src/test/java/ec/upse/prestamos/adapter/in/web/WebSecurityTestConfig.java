package ec.upse.prestamos.adapter.in.web;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuracion de seguridad minima para las pruebas de controladores.
 * Activa la seguridad por metodo (@PreAuthorize) y fija 401 para el anonimo y
 * 403 para el autenticado sin permiso. El CSRF se desactiva aqui porque se
 * prueba aparte en la prueba de seguridad integrada. Un mock-user demuestra la
 * autorizacion, no login real, hashing ni persistencia.
 */
@TestConfiguration
@EnableMethodSecurity
class WebSecurityTestConfig {

    @Bean
    SecurityFilterChain testFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                                res.sendError(HttpServletResponse.SC_UNAUTHORIZED))
                        .accessDeniedHandler((req, res, ex) ->
                                res.sendError(HttpServletResponse.SC_FORBIDDEN)));
        return http.build();
    }
}
