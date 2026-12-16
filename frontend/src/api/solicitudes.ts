import { api } from './http';
import type { Solicitud } from '../types';

export function crearSolicitud(equipoId: number, inicio: string, fin: string): Promise<Solicitud> {
  return api<Solicitud>('/api/solicitudes', 'POST', { equipoId, inicio, fin });
}

export function listarPropias(): Promise<Solicitud[]> {
  return api<Solicitud[]>('/api/solicitudes/mias');
}

export function cancelarPropia(id: number): Promise<Solicitud> {
  return api<Solicitud>(`/api/solicitudes/${id}/cancelar`, 'POST');
}

export function listarTodas(): Promise<Solicitud[]> {
  return api<Solicitud[]>('/api/solicitudes');
}

export function aprobar(id: number): Promise<Solicitud> {
  return api<Solicitud>(`/api/solicitudes/${id}/aprobar`, 'POST');
}

export function rechazar(id: number): Promise<Solicitud> {
  return api<Solicitud>(`/api/solicitudes/${id}/rechazar`, 'POST');
}

export function entregar(id: number): Promise<Solicitud> {
  return api<Solicitud>(`/api/solicitudes/${id}/entregar`, 'POST');
}

export function devolver(id: number): Promise<Solicitud> {
  return api<Solicitud>(`/api/solicitudes/${id}/devolver`, 'POST');
}
