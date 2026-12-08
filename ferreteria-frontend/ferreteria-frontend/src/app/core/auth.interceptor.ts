import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  // X-Requested-With evita la ventana de clave del navegador
  let headers = req.headers.set('X-Requested-With', 'XMLHttpRequest');
  if (auth.token && !headers.has('Authorization')) {
    headers = headers.set('Authorization', `Basic ${auth.token}`);
  }
  return next(req.clone({ headers })).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && auth.usuario()) {
        auth.salir();
      }
      return throwError(() => error);
    }),
  );
};
