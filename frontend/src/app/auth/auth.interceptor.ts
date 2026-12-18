import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';

import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';

import { AuthService } from './auth.service';
import { environment } from '../../env/environment';

const API_URL = `${environment.apiHost}/api/`;

const PUBLIC_AUTH_ENDPOINTS = [
  `${API_URL}auth/login`,
  `${API_URL}auth/signup`,
  `${API_URL}auth/refresh`,
  `${API_URL}auth/logout`,
  `${API_URL}auth/check-identifier`,
  `${API_URL}auth/activate`,
  `${API_URL}auth/forgot-password`,
  `${API_URL}auth/reset-password`,
];


// Adds the access token without changing other request headers.
function authorizeRequest(request: HttpRequest<unknown>, token: string): HttpRequest<unknown> {
  return request.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
}

// Adds access tokens and retries unauthorized requests after refresh.
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);

  if (!req.url.startsWith(API_URL)) {
    return next(req);
  }

  if (PUBLIC_AUTH_ENDPOINTS.includes(req.url)) {
    return next(req);
  }

  const token = authService.getToken();
  const refreshToken = authService.getRefreshToken();

  if (token === null) {
    return next(req);
  }

  const authorizedReq = authorizeRequest(req, token);

  return next(authorizedReq).pipe(
    catchError((error: unknown) => {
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
        return next(authorizeRequest(req, currentToken));
      }

      return authService.refreshAccessToken().pipe(
        switchMap((newToken) => {
          return next(authorizeRequest(req, newToken));
        })
      );
    })
  );
};
