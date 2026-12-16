// Gestion del token CSRF.
//
// El token NO se guarda en localStorage; vive solo en memoria mientras la
// pagina esta abierta. Se obtiene del endpoint /api/csrf antes de cada peticion
// que cambia estado y se invalida tras login y logout, porque esos eventos
// pueden renovar el token anterior.

interface CsrfInfo {
  token: string;
  headerName: string;
}

let cache: CsrfInfo | null = null;

export async function obtenerCsrf(): Promise<CsrfInfo> {
  if (cache) {
    return cache;
  }
  const res = await fetch('/api/csrf', { credentials: 'include' });
  if (!res.ok) {
    throw new Error('No se pudo obtener el token CSRF');
  }
  const data = (await res.json()) as CsrfInfo;
  cache = data;
  return data;
}

export function invalidarCsrf(): void {
  cache = null;
}
