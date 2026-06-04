export type EstadoCredito = 'PENDIENTE' | 'APROBADO' | 'RECHAZADO';

export interface SolicitudCredito {
  id: number;
  clienteNombre: string;
  clienteIdentificacion: string;
  monto: number;
  plazoMeses: number;
  tasaInteres: number;
  cuotaMensual: number;
  ingresoMensual: number;
  proposito: string;
  estado: EstadoCredito;
  comentario: string | null;
  fechaCreacion: string;
  fechaActualizacion: string | null;
}

export interface CreateSolicitudRequest {
  monto: number;
  plazoMeses: number;
  ingresoMensual: number;
  proposito: string;
}

export interface CambiarEstadoRequest {
  estado: Exclude<EstadoCredito, 'PENDIENTE'>;
  comentario: string;
}
