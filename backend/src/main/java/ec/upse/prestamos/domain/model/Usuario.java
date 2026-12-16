package ec.upse.prestamos.domain.model;

/**
 * Usuario del dominio. El identificador y el propietario de una solicitud
 * se derivan del usuario autenticado; nunca de datos enviados por el cliente.
 */
public record Usuario(Long id, String username, Rol rol) {
}
