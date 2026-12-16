export type Rol = 'SOLICITANTE' | 'LABORATORISTA';

export type EstadoEquipo = 'DISPONIBLE' | 'FUERA_DE_SERVICIO';

export type EstadoSolicitud =
  | 'PENDIENTE'
  | 'APROBADA'
  | 'RECHAZADA'
  | 'CANCELADA'
  | 'ENTREGADA'
  | 'DEVUELTA';

export interface Usuario {
  username: string;
  rol: Rol;
}

export interface Equipo {
  id: number;
  codigo: string;
  nombre: string;
  categoria: string;
  estado: EstadoEquipo;
}

export interface Solicitud {
  id: number;
  equipoId: number;
  solicitanteId: number;
  inicio: string;
  fin: string;
  estado: EstadoSolicitud;
}
