import { useState } from 'react';
import type { Equipo } from '../types';
import { crearSolicitud } from '../api/solicitudes';
import { HttpError } from '../api/http';

interface Props {
  equipo: Equipo;
  onCerrar: () => void;
  onHecho: () => void;
}

export default function NuevaSolicitud({ equipo, onCerrar, onHecho }: Props) {
  const [inicio, setInicio] = useState('');
  const [fin, setFin] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [ok, setOk] = useState(false);

  async function enviar(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      // El input datetime-local da "2026-12-20T08:00"; el backend acepta ISO.
      await crearSolicitud(equipo.id, inicio, fin);
      setOk(true);
      setTimeout(onHecho, 800);
    } catch (err) {
      setError(err instanceof HttpError ? err.message : 'No se pudo crear la solicitud');
    }
  }

  return (
    <div className="modal-fondo" onClick={onCerrar}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <h3>Reservar {equipo.nombre}</h3>
        <p className="subtitulo">{equipo.codigo}</p>

        {ok ? (
          <p className="exito">Solicitud creada. Queda pendiente de aprobacion.</p>
        ) : (
          <form onSubmit={enviar}>
            <label>
              Inicio
              <input type="datetime-local" value={inicio} onChange={(e) => setInicio(e.target.value)} required />
            </label>
            <label>
              Fin
              <input type="datetime-local" value={fin} onChange={(e) => setFin(e.target.value)} required />
            </label>

            {error && <p className="error">{error}</p>}

            <div className="acciones">
              <button type="button" className="secundario" onClick={onCerrar}>Cancelar</button>
              <button type="submit">Solicitar</button>
            </div>
          </form>
        )}
      </div>
    </div>
  );
}
