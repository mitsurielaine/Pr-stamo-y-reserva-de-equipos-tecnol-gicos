package ec.upse.prestamos.adapter.in.web;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Entrega el token CSRF vigente para que el frontend lo envie en las peticiones
 * que cambian estado. El mecanismo de obtencion es libre; aqui se expone un
 * endpoint simple. Spring tambien deja el token en la cookie XSRF-TOKEN.
 */
@RestController
public class CsrfController {

    @GetMapping("/api/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of(
                "token", token.getToken(),
                "headerName", token.getHeaderName(),
                "parameterName", token.getParameterName());
    }
}
