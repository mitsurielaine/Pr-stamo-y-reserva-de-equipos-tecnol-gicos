package ec.upse.prestamos.adapter.out.persistence;

import ec.upse.prestamos.adapter.out.persistence.repository.SpringDataUsuarioRepository;
import ec.upse.prestamos.application.port.out.UsuarioRepository;
import ec.upse.prestamos.domain.model.Usuario;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UsuarioRepositoryAdapter implements UsuarioRepository {

    private final SpringDataUsuarioRepository jpa;

    public UsuarioRepositoryAdapter(SpringDataUsuarioRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Usuario> porUsername(String username) {
        return jpa.findByUsername(username).map(PersistenceMapper::aDominio);
    }

    @Override
    public Optional<Usuario> porId(Long id) {
        return jpa.findById(id).map(PersistenceMapper::aDominio);
    }
}
