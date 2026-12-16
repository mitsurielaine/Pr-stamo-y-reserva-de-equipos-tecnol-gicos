import { useEffect, useState } from 'react';
import type { EstadoSolicitud, Solicitud } from '../types';
import { aprobar, devolver, entregar, listarTodas, rechazar } from '../api/solicitudes';
import { HttpError } from '../api/http';

export default function AdminSolicitudes() {
  const [solicitudes, setSolicitudes] = useState<Solicitud[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [filtro, setFiltro] = useState<EstadoSolicitud | 'TODAS'>('TODAS');

  function cargar() {
    listarTodas().then(setSolicitudes).catch((e) => setError(mensaje(e)));
  }

  useEffect(cargar, []);

  async function accion(fn: (id: number) => Promise<Solicitud>, id: number) {
    setError(null);
    try {
      await fn(id);
      cargar();
    } catch (err) {
      setError(mensaje(err));
    }
  }

  const visibles = solicitudes.filter((s) => filtro === 'TODAS' || s.estado === filtro);

  return (
    <section>
      <h2>Todas las solicitudes</h2>
      {error && <p className="error">{error}</p>}

      <label className="filtro">
        Filtrar por estado:
        <select value={filtro} onChange={(e) => setFiltro(e.target.value as EstadoSolicitud | 'TODAS')}>
          <option value="TODAS">Todas</option>
          <option value="PENDIENTE">Pendiente</option>
          <option value="APROBADA">Aprobada</option>
          <option value="ENTREGADA">Entregada</option>
          <option value="DEVUELTA">Devuelta</option>
          <option value="RECHAZADA">Rechazada</option>
          <option value="CANCELADA">Cancelada</option>
        </select>
      </label>

      <table>
        <thead>
          <tr>
            <th>#</th>
            <th>Equipo</th>
            <th>Solicitante</th>
            <th>Inicio</th>
            <th>Fin</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {visibles.map((s) => (
            <tr key={s.id}>
              <td>{s.id}</td>
              <td>{s.equipoId}</td>
              <td>{s.solicitanteId}</td>
              <td>{fecha(s.inicio)}</td>
              <td>{fecha(s.fin)}</td>
              <td><span className={`estado ${s.estado}`}>{s.estado}</span></td>
              <td className="acciones-fila">
                {s.estado === 'PENDIENTE' && (
                  <>
                    <button onClick={() => accion(aprobar, s.id)}>Aprobar</button>
                    <button className="secundario" onClick={() => accion(rechazar, s.id)}>Rechazar</button>
                  </>
                )}
                {s.estado === 'APROBADA' && (
                  <button onClick={() => accion(entregar, s.id)}>Entregar</button>
                )}
                {s.estado === 'ENTREGADA' && (
                  <button onClick={() => accion(devolver, s.id)}>Registrar devolucion</button>
                )}
              </td>
            </tr>
          ))}
          {visibles.length === 0 && (
            <tr><td colSpan={7} className="vacio">No hay solicitudes para este filtro.</td></tr>
          )}
        </tbody>
      </table>
    </section>
  );
}

function fecha(iso: string): string {
  return new Date(iso).toLocaleString();
}

function mensaje(e: unknown): string {
  return e instanceof HttpError ? e.message : 'Ocurrio un error';
}
