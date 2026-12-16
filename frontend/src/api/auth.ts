import { api } from './http';
import { invalidarCsrf } from './csrf';
import type { Usuario } from '../types';

export async function login(username: string, password: string): Promise<Usuario> {
  const usuario = await api<Usuario>('/api/auth/login', 'POST', { username, password });
  // El login renueva la sesion y puede renovar el token CSRF: lo invalidamos
  // para que la proxima mutacion obtenga uno vigente.
  invalidarCsrf();
  return usuario;
}

export async function logout(): Promise<void> {
  await api<void>('/api/auth/logout', 'POST');
  invalidarCsrf();
}

export async function me(): Promise<Usuario> {
  return api<Usuario>('/api/auth/me');
}
