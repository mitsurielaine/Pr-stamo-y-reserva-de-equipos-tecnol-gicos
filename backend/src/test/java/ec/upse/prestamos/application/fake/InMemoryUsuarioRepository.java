package ec.upse.prestamos.application.fake;

import ec.upse.prestamos.application.port.out.UsuarioRepository;
import ec.upse.prestamos.domain.model.Usuario;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUsuarioRepository implements UsuarioRepository {

    private final Map<String, Usuario> porUsername = new LinkedHashMap<>();
    private final Map<Long, Usuario> porId = new LinkedHashMap<>();

    public Usuario agregar(Usuario usuario) {
        porUsername.put(usuario.username(), usuario);
        porId.put(usuario.id(), usuario);
        return usuario;
    }

    @Override
    public Optional<Usuario> porUsername(String username) {
        return Optional.ofNullable(porUsername.get(username));
    }

    @Override
    public Optional<Usuario> porId(Long id) {
        return Optional.ofNullable(porId.get(id));
    }
}
