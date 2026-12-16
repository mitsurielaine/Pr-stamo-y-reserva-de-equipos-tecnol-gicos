package ec.upse.prestamos.application.port.in;

import ec.upse.prestamos.domain.model.Equipo;
import ec.upse.prestamos.domain.model.EstadoEquipo;

import java.util.List;

/**
 * Puerto de entrada: operaciones sobre el catalogo de equipos.
 * Listar lo puede hacer cualquier usuario autenticado; registrar y cambiar
 * estado solo el LABORATORISTA (autorizacion aplicada en el adaptador web).
 */
public interface GestionarCatalogoUseCase {

    List<Equipo> listar();

    Equipo registrar(String codigo, String nombre, String categoria);

    Equipo cambiarEstado(Long equipoId, EstadoEquipo nuevoEstado);
}
