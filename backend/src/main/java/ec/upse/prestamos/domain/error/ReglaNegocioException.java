package ec.upse.prestamos.domain.error;

/**
 * Error de regla de negocio del dominio. Es determinista: la misma entrada
 * invalida produce siempre el mismo error. No depende de infraestructura.
 */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
