import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import {
  CambiarEstadoRequest,
  CreateSolicitudRequest,
  EstadoCredito,
  SolicitudCredito,
} from '../models/credit.model';

@Injectable({ providedIn: 'root' })
export class CreditService {
  private readonly http    = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/solicitudes`;

  list(estado?: EstadoCredito | ''): Observable<SolicitudCredito[]> {
    let params = new HttpParams();
    if (estado) params = params.set('estado', estado);
    return this.http
      .get<ApiResponse<SolicitudCredito[]>>(this.baseUrl, { params })
      .pipe(map(r => r.body));
  }

  misSolicitudes(): Observable<SolicitudCredito[]> {
    return this.http
      .get<ApiResponse<SolicitudCredito[]>>(`${this.baseUrl}/mis-solicitudes`)
      .pipe(map(r => r.body));
  }

  create(request: CreateSolicitudRequest): Observable<SolicitudCredito> {
    return this.http
      .post<ApiResponse<SolicitudCredito>>(this.baseUrl, request)
      .pipe(map(r => r.body));
  }

  cambiarEstado(id: number, request: CambiarEstadoRequest): Observable<SolicitudCredito> {
    return this.http
      .patch<ApiResponse<SolicitudCredito>>(`${this.baseUrl}/${id}/estado`, request)
      .pipe(map(r => r.body));
  }
}
