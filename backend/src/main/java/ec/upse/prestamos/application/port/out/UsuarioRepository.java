package ec.upse.prestamos.application.port.out;

import ec.upse.prestamos.domain.model.Usuario;

import java.util.Optional;

/**
 * Puerto de salida para resolver el usuario autenticado.
 */
public interface UsuarioRepository {

    Optional<Usuario> porUsername(String username);

    Optional<Usuario> porId(Long id);
}
