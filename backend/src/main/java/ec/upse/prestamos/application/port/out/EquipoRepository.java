package ec.upse.prestamos.application.port.out;

import ec.upse.prestamos.domain.model.Equipo;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida hacia la persistencia de equipos.
 * El dominio y la aplicacion dependen de esta interfaz, no de JPA.
 */
public interface EquipoRepository {

    List<Equipo> listarTodos();

    Optional<Equipo> porId(Long id);

    Equipo guardar(Equipo equipo);
}
