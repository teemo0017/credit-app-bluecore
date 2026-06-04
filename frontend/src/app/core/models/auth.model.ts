export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegistroRequest {
  nombre: string;
  usuario: string;
  correo: string;
  edad: number;
  sexo: string;
  identificacion: string;
  telefono: string;
  contrasena: string;
}

export interface AuthResponse {
  token: string;
  rol: string;
}
