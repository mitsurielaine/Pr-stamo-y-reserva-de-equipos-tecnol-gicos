package ec.upse.prestamos.config;

import ec.upse.prestamos.adapter.out.persistence.entity.EquipoJpaEntity;
import ec.upse.prestamos.adapter.out.persistence.entity.UsuarioJpaEntity;
import ec.upse.prestamos.adapter.out.persistence.repository.SpringDataEquipoRepository;
import ec.upse.prestamos.adapter.out.persistence.repository.SpringDataUsuarioRepository;
import ec.upse.prestamos.domain.model.EstadoEquipo;
import ec.upse.prestamos.domain.model.Rol;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Carga cuentas sinteticas de demostracion y unas unidades de ejemplo la
 * primera vez que arranca la aplicacion. Es idempotente: no duplica datos.
 *
 * Datos 100% inventados. Las contrasenas se guardan con el PasswordEncoder
 * adaptativo (BCrypt), nunca en texto plano.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final SpringDataUsuarioRepository usuarios;
    private final SpringDataEquipoRepository equipos;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(SpringDataUsuarioRepository usuarios,
                      SpringDataEquipoRepository equipos,
                      PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.equipos = equipos;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() == 0) {
            usuarios.saveAll(List.of(
                    new UsuarioJpaEntity("lab1", passwordEncoder.encode("Lab12345"), Rol.LABORATORISTA),
                    new UsuarioJpaEntity("juan", passwordEncoder.encode("Juan12345"), Rol.SOLICITANTE),
                    new UsuarioJpaEntity("maria", passwordEncoder.encode("Maria12345"), Rol.SOLICITANTE)));
        }

        if (equipos.count() == 0) {
            equipos.saveAll(List.of(
                    new EquipoJpaEntity(null, "LAP-001", "Laptop Dell Latitude", "Laptop", EstadoEquipo.DISPONIBLE),
                    new EquipoJpaEntity(null, "LAP-002", "Laptop HP ProBook", "Laptop", EstadoEquipo.DISPONIBLE),
                    new EquipoJpaEntity(null, "PRO-001", "Proyector Epson PowerLite", "Proyector", EstadoEquipo.DISPONIBLE),
                    new EquipoJpaEntity(null, "PRO-002", "Proyector BenQ", "Proyector", EstadoEquipo.FUERA_DE_SERVICIO)));
        }
    }
}
