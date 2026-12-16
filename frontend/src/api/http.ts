import { obtenerCsrf } from './csrf';

export class HttpError extends Error {
  constructor(public status: number, message: string) {
    super(message);
  }
}

const METODOS_MUTANTES = new Set(['POST', 'PUT', 'PATCH', 'DELETE']);

/**
 * Envoltorio sobre fetch:
 *  - envia siempre las cookies (sesion server-side),
 *  - para metodos que cambian estado, adjunta el token CSRF vigente,
 *  - traduce respuestas de error a HttpError con el mensaje del backend.
 */
export async function api<T>(url: string, metodo = 'GET', cuerpo?: unknown): Promise<T> {
  const headers: Record<string, string> = {};
  const opciones: RequestInit = { method: metodo, credentials: 'include', headers };

  if (cuerpo !== undefined) {
    headers['Content-Type'] = 'application/json';
    opciones.body = JSON.stringify(cuerpo);
  }

  if (METODOS_MUTANTES.has(metodo)) {
    const csrf = await obtenerCsrf();
    headers[csrf.headerName] = csrf.token;
  }

  const res = await fetch(url, opciones);

  if (!res.ok) {
    let mensaje = `Error ${res.status}`;
    try {
      const data = await res.json();
      if (data && data.mensaje) {
        mensaje = data.mensaje;
      }
    } catch {
      // respuesta sin cuerpo JSON
    }
    throw new HttpError(res.status, mensaje);
  }

  if (res.status === 204) {
    return undefined as T;
  }
  const texto = await res.text();
  return (texto ? JSON.parse(texto) : undefined) as T;
}
