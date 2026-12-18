import {
  HttpErrorResponse,
  HttpInterceptorFn,
} from '@angular/common/http';

import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';

import { AuthService } from './auth.service';
import { environment } from '../../env/environment';

// Adds access tokens and retries unauthorized requests after refresh.
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);

  const apiUrl = `${environment.apiHost}/api/`;

  if (!req.url.startsWith(apiUrl)) {
    return next(req);
  }

  const publicAuthEndpoints = [
    `${apiUrl}auth/login`,
    `${apiUrl}auth/signup`,
    `${apiUrl}auth/refresh`,
    `${apiUrl}auth/logout`,
    `${apiUrl}auth/check-identifier`,
    `${apiUrl}auth/activate`,
    `${apiUrl}auth/forgot-password`,
    `${apiUrl}auth/reset-password`,
  ];

  if (publicAuthEndpoints.includes(req.url)) {
    return next(req);
  }

  const token = authService.getToken();
  const refreshToken = authService.getRefreshToken();

  if (token === null) {
    return next(req);
  }

  const authorizedReq = req.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`,
    },
  });

  return next(authorizedReq).pipe(
    catchError((error) => {
      if (
        !(error instanceof HttpErrorResponse) ||
        error.status !== 401 ||
        refreshToken === null ||
        authService.getRefreshToken() !== refreshToken
      ) {
        return throwError(() => error);
      }

      const currentToken = authService.getToken();

      if (currentToken !== null && currentToken !== token) {
        return next(req.clone({
          setHeaders: {
            Authorization: `Bearer ${currentToken}`,
          },
        }));
      }

      return authService.refreshAccessToken().pipe(
        switchMap((newToken) => {
          const retriedReq = req.clone({
            setHeaders: {
              Authorization: `Bearer ${newToken}`,
            },
          });

          return next(retriedReq);
        })
      );
    })
  );
};
