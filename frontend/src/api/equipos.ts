import { api } from './http';
import type { Equipo, EstadoEquipo } from '../types';

export function listarEquipos(): Promise<Equipo[]> {
  return api<Equipo[]>('/api/equipos');
}

export function registrarEquipo(codigo: string, nombre: string, categoria: string): Promise<Equipo> {
  return api<Equipo>('/api/equipos', 'POST', { codigo, nombre, categoria });
}

export function cambiarEstadoEquipo(id: number, estado: EstadoEquipo): Promise<Equipo> {
  return api<Equipo>(`/api/equipos/${id}/estado`, 'PATCH', { estado });
}
