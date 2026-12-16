package ec.upse.prestamos.adapter.in.web;

import ec.upse.prestamos.adapter.in.web.dto.ErrorResponse;
import ec.upse.prestamos.application.error.OperacionNoPermitidaException;
import ec.upse.prestamos.application.error.RecursoNoEncontradoException;
import ec.upse.prestamos.domain.error.ReglaNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduce las excepciones de dominio/aplicacion a respuestas HTTP claras.
 * 401 (anonimo) y 403 (rol equivocado) los maneja Spring Security; aqui se
 * cubren las reglas de negocio, los recursos inexistentes, la propiedad y la
 * validacion de entrada.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Transiciones invalidas y demas reglas de negocio -> 409 Conflict. */
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorResponse> reglaNegocio(ReglaNegocioException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("REGLA_NEGOCIO", ex.getMessage()));
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(RecursoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("NO_ENCONTRADO", ex.getMessage()));
    }

    /** El recurso no pertenece al usuario autenticado -> 403. */
    @ExceptionHandler(OperacionNoPermitidaException.class)
    public ResponseEntity<ErrorResponse> noPermitida(OperacionNoPermitidaException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse("NO_PERMITIDO", ex.getMessage()));
    }

    /** Credenciales invalidas en el login -> 401. */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> credencialesInvalidas(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("NO_AUTENTICADO", "Credenciales invalidas"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validacion(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .orElse("Datos invalidos");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("VALIDACION", detalle));
    }
}
