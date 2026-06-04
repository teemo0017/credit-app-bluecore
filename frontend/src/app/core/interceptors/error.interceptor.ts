import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../services/auth.service';
import { ApiResponse, BackendError, CodigoEstado, CuerpoError } from '../models/api-response.model';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 0) {
        return throwError(() => new BackendError(
          CodigoEstado.ERROR_INTERNO,
          'No se pudo conectar con el servidor. Verifica que el backend este activo.',
        ));
      }

      if (error.status === 401 && !req.url.includes('/auth/login')) {
        auth.logout();
        router.navigate(['/login']);
      }

      const apiResponse = error.error as ApiResponse<CuerpoError> | undefined;
      const codigo  = (apiResponse?.status?.code ?? CodigoEstado.ERROR_INTERNO) as CodigoEstado;
      const mensaje = apiResponse?.body?.mensaje ?? 'Ocurrio un error inesperado.';
      const errores = apiResponse?.body?.errores ?? [];

      return throwError(() => new BackendError(codigo, mensaje, errores));
    }),
  );
};
