export interface FieldErrorDetail {
  field: string;
  message: string;
}

/** Espejo de la estructura ApiError del backend. */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  errors: FieldErrorDetail[] | null;
}
