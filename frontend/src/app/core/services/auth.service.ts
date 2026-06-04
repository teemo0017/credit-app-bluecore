import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, tap } from 'rxjs';

import { environment } from '../../../environments/environment';
import { AuthResponse, LoginRequest, RegistroRequest } from '../models/auth.model';
import { ApiResponse } from '../models/api-response.model';

const TOKEN_KEY = 'credit_token';
const ROL_KEY   = 'credit_rol';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http    = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/auth`;

  private readonly token = signal<string | null>(localStorage.getItem(TOKEN_KEY));
  private readonly rol   = signal<string | null>(localStorage.getItem(ROL_KEY));

  readonly isAuthenticated = computed(() => this.token() !== null);
  readonly isAdmin         = computed(() => this.rol() === 'ADMINISTRADOR');
  readonly isUsuario       = computed(() => this.rol() === 'USUARIO');

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.baseUrl}/login`, credentials).pipe(
      tap(res => this.guardarSesion(res.body)),
      map(res => res.body),
    );
  }

  registro(data: RegistroRequest): Observable<AuthResponse> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.baseUrl}/registro`, data).pipe(
      tap(res => this.guardarSesion(res.body)),
      map(res => res.body),
    );
  }

  logout(): void {
    this.token.set(null);
    this.rol.set(null);
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(ROL_KEY);
  }

  getToken(): string | null {
    return this.token();
  }

  getRol(): string | null {
    return this.rol();
  }

  private guardarSesion(auth: AuthResponse): void {
    this.token.set(auth.token);
    this.rol.set(auth.rol);
    localStorage.setItem(TOKEN_KEY, auth.token);
    localStorage.setItem(ROL_KEY, auth.rol);
  }
}
