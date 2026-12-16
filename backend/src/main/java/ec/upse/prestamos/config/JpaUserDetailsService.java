package ec.upse.prestamos.config;

import ec.upse.prestamos.adapter.out.persistence.repository.SpringDataUsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Carga el usuario y su hash desde la tabla usuarios para que el
 * AuthenticationManager valide la contrasena. El rol se expone como autoridad
 * ROLE_&lt;ROL&gt; para que funcionen hasRole(...) y @PreAuthorize.
 */
@Service
public class JpaUserDetailsService implements UserDetailsService {

    private final SpringDataUsuarioRepository usuarios;

    public JpaUserDetailsService(SpringDataUsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return usuarios.findByUsername(username)
                .map(u -> new User(
                        u.getUsername(),
                        u.getPasswordHash(),
                        List.of(new SimpleGrantedAuthority("ROLE_" + u.getRol().name()))))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }
}
