import { useEffect, useState } from 'react';
import type { Solicitud } from '../types';
import { cancelarPropia, listarPropias } from '../api/solicitudes';
import { HttpError } from '../api/http';

export default function MisSolicitudes() {
  const [solicitudes, setSolicitudes] = useState<Solicitud[]>([]);
  const [error, setError] = useState<string | null>(null);

  function cargar() {
    listarPropias().then(setSolicitudes).catch((e) => setError(mensaje(e)));
  }

  useEffect(cargar, []);

  async function cancelar(id: number) {
    setError(null);
    try {
      await cancelarPropia(id);
      cargar();
    } catch (err) {
      setError(mensaje(err));
    }
  }

  const cancelable = (s: Solicitud) => s.estado === 'PENDIENTE' || s.estado === 'APROBADA';

  return (
    <section>
      <h2>Mis solicitudes</h2>
      {error && <p className="error">{error}</p>}

      <table>
        <thead>
          <tr>
            <th>#</th>
            <th>Equipo</th>
            <th>Inicio</th>
            <th>Fin</th>
            <th>Estado</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {solicitudes.map((s) => (
            <tr key={s.id}>
              <td>{s.id}</td>
              <td>{s.equipoId}</td>
              <td>{fecha(s.inicio)}</td>
              <td>{fecha(s.fin)}</td>
              <td><span className={`estado ${s.estado}`}>{s.estado}</span></td>
              <td>
                {cancelable(s) && (
                  <button className="secundario" onClick={() => cancelar(s.id)}>Cancelar</button>
                )}
              </td>
            </tr>
          ))}
          {solicitudes.length === 0 && (
            <tr><td colSpan={6} className="vacio">Aun no tiene solicitudes.</td></tr>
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
