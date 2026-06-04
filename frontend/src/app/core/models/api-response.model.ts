export enum CodigoEstado {
  // Exito
  EXITO = 'EXITO',

  // Errores genericos HTTP
  ERROR_VALIDACION      = 'ERROR_VALIDACION',
  ERROR_SOLICITUD       = 'ERROR_SOLICITUD',
  ERROR_CREDENCIALES    = 'ERROR_CREDENCIALES',
  ERROR_NO_ENCONTRADO   = 'ERROR_NO_ENCONTRADO',
  ERROR_NO_AUTORIZADO   = 'ERROR_NO_AUTORIZADO',
  ERROR_INTERNO         = 'ERROR_INTERNO',

  // Errores de negocio — solicitud de credito
  MONTO_MINIMO          = 'MONTO_MINIMO',
  MONTO_MAXIMO          = 'MONTO_MAXIMO',
  PLAZO_MINIMO          = 'PLAZO_MINIMO',
  PLAZO_MAXIMO          = 'PLAZO_MAXIMO',
  COMENTARIO_REQUERIDO  = 'COMENTARIO_REQUERIDO',
  ESTADO_DESTINO_INVALIDO = 'ESTADO_DESTINO_INVALIDO',
  SOLICITUD_YA_RESUELTA = 'SOLICITUD_YA_RESUELTA',

  // Errores de negocio — registro de cliente
  USUARIO_DUPLICADO       = 'USUARIO_DUPLICADO',
  CORREO_DUPLICADO        = 'CORREO_DUPLICADO',
  IDENTIFICACION_DUPLICADA = 'IDENTIFICACION_DUPLICADA',
}

export interface ApiStatus {
  code: CodigoEstado;
}

export interface ErrorCampo {
  campo: string;
  mensaje: string;
}

export interface CuerpoError {
  mensaje: string;
  errores: ErrorCampo[] | null;
}

export interface ApiResponse<T> {
  body: T;
  status: ApiStatus;
}

export class BackendError extends Error {
  constructor(
    public readonly codigo: CodigoEstado,
    mensaje: string,
    public readonly errores: ErrorCampo[] = [],
  ) {
    super(mensaje);
  }
}
