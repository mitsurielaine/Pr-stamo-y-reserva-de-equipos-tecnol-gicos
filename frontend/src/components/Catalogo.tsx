import { useEffect, useState } from 'react';
import type { Equipo } from '../types';
import { cambiarEstadoEquipo, listarEquipos, registrarEquipo } from '../api/equipos';
import { HttpError } from '../api/http';
import NuevaSolicitud from './NuevaSolicitud';

export default function Catalogo({ esLaboratorista }: { esLaboratorista: boolean }) {
  const [equipos, setEquipos] = useState<Equipo[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [reservando, setReservando] = useState<Equipo | null>(null);

  // Formulario de alta (laboratorista)
  const [codigo, setCodigo] = useState('');
  const [nombre, setNombre] = useState('');
  const [categoria, setCategoria] = useState('');

  function cargar() {
    listarEquipos().then(setEquipos).catch((e) => setError(mensaje(e)));
  }

  useEffect(cargar, []);

  async function agregar(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await registrarEquipo(codigo, nombre, categoria);
      setCodigo('');
      setNombre('');
      setCategoria('');
      cargar();
    } catch (err) {
      setError(mensaje(err));
    }
  }

  async function alternarEstado(equipo: Equipo) {
    setError(null);
    const nuevo = equipo.estado === 'DISPONIBLE' ? 'FUERA_DE_SERVICIO' : 'DISPONIBLE';
    try {
      await cambiarEstadoEquipo(equipo.id, nuevo);
      cargar();
    } catch (err) {
      setError(mensaje(err));
    }
  }

  return (
    <section>
      <h2>Catalogo de equipos</h2>
      {error && <p className="error">{error}</p>}

      {esLaboratorista && (
        <form className="fila-form" onSubmit={agregar}>
          <input placeholder="Codigo" value={codigo} onChange={(e) => setCodigo(e.target.value)} required />
          <input placeholder="Nombre" value={nombre} onChange={(e) => setNombre(e.target.value)} required />
          <input placeholder="Categoria" value={categoria} onChange={(e) => setCategoria(e.target.value)} required />
          <button type="submit">Agregar unidad</button>
        </form>
      )}

      <table>
        <thead>
          <tr>
            <th>Codigo</th>
            <th>Nombre</th>
            <th>Categoria</th>
            <th>Estado</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {equipos.map((eq) => (
            <tr key={eq.id}>
              <td>{eq.codigo}</td>
              <td>{eq.nombre}</td>
              <td>{eq.categoria}</td>
              <td><span className={`estado ${eq.estado}`}>{eq.estado}</span></td>
              <td>
                {esLaboratorista ? (
                  <button className="secundario" onClick={() => alternarEstado(eq)}>
                    {eq.estado === 'DISPONIBLE' ? 'Poner fuera de servicio' : 'Reactivar'}
                  </button>
                ) : (
                  eq.estado === 'DISPONIBLE' && (
                    <button onClick={() => setReservando(eq)}>Reservar</button>
                  )
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {reservando && (
        <NuevaSolicitud
          equipo={reservando}
          onCerrar={() => setReservando(null)}
          onHecho={() => setReservando(null)}
        />
      )}
    </section>
  );
}

function mensaje(e: unknown): string {
  return e instanceof HttpError ? e.message : 'Ocurrio un error';
}
