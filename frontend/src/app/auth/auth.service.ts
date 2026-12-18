import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

import { ChangePasswordData } from './auth.model';
import {
  Observable,
  switchMap,
  tap,
  map,
  catchError,
  throwError,
  of,
  finalize,
  shareReplay,
  timeout,
} from 'rxjs';

import { environment } from '../../env/environment';

import type {
  RegisterUserData,
  LoginData,
  UserTokenState,
  CurrentUserData,
  ForgotPasswordData,
  ResetPasswordData,
} from './auth.model';

import type { UserProfileData } from '../users/user.model';

// Manages authentication, tokens and account operations.
@Injectable({ providedIn: 'root' })
export class AuthService {

  // ===== Dependencies =====

  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);


  // ===== Session state =====

  private readonly accessToken = signal<string | null>(null);

  private refreshToken: string | null =
    localStorage.getItem('refreshToken');

  private readonly currentUserState =
    signal<CurrentUserData | null>(null);

  readonly currentUser = this.currentUserState.asReadonly();

  private refreshTimer: ReturnType<typeof setTimeout> | null = null;

  private refreshRequest: Observable<string> | null = null;


  // ===== Login and logout =====

  login(data: LoginData): Observable<CurrentUserData> {
    this.logout();

    return this.http.post<UserTokenState>(
      `${environment.apiHost}/api/auth/login`,
      data
    ).pipe(
      switchMap((response) => {
        this.saveTokens(response);

        return this.getMyInfo();
      }),
      tap((user) => {
        this.currentUserState.set(user);
      }),
      catchError((error) => {
        this.logout();

        return throwError(() => error);
      })
    );
  }

  logout(): void {
    const refreshToken = this.getRefreshToken();

    this.clearSession();

    if (refreshToken !== null) {
      this.http.post<void>(
        `${environment.apiHost}/api/auth/logout`,
        { token: refreshToken }
      ).subscribe({
        error: () => {
          console.warn('Could not revoke the server session.');
        }
      });
    }
  }


  // ===== Token management =====

  getToken(): string | null {
    return this.accessToken();
  }

  getRefreshToken(): string | null {
    return this.refreshToken;
  }

  tokenIsPresent(): boolean {
    return this.getToken() !== null;
  }

  private saveTokens(response: UserTokenState): void {
    localStorage.setItem('accessToken', response.accessToken);
    localStorage.setItem('refreshToken', response.refreshToken);

    this.refreshToken = response.refreshToken;
    this.accessToken.set(response.accessToken);

    const refreshDelay = Math.max(
      1000,
      response.expiresIn - Math.min(60000, response.expiresIn / 5)
    );

    this.scheduleRefresh(refreshDelay);
  }

  private clearSession(): void {
    if (this.refreshTimer !== null) {
      clearTimeout(this.refreshTimer);
      this.refreshTimer = null;
    }

    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');

    this.refreshToken = null;
    this.refreshRequest = null;
    this.accessToken.set(null);
    this.currentUserState.set(null);
  }


  // ===== Persistent authentication =====

  restoreSession(): Observable<CurrentUserData | null> {
    const refreshToken = this.getRefreshToken();

    if (refreshToken === null) {
      this.clearSession();
      return of(null);
    }

    return this.refreshAccessToken().pipe(
      switchMap(() => this.getMyInfo()),
      tap((user) => {
        if (this.getRefreshToken() === refreshToken) {
          this.currentUserState.set(user);
        }
      }),
      catchError((error) => {
        this.handleSessionError(error, refreshToken);

        return of(null);
      })
    );
  }

  refreshAccessToken(): Observable<string> {
    if (this.refreshRequest !== null) {
      return this.refreshRequest;
    }

    const refreshToken = this.getRefreshToken();

    if (refreshToken === null) {
      return throwError(() => new Error('No active session.'));
    }

    const request: Observable<string> = this.http.post<UserTokenState>(
      `${environment.apiHost}/api/auth/refresh`,
      { token: refreshToken }
    ).pipe(
      timeout(10000),
      map((response) => {
        if (this.getRefreshToken() !== refreshToken) {
          throw new Error('Session has changed.');
        }

        this.saveTokens(response);

        return response.accessToken;
      }),
      catchError((error) => {
        this.handleSessionError(error, refreshToken);

        return throwError(() => error);
      }),
      finalize(() => {
        if (this.refreshRequest === request) {
          this.refreshRequest = null;
        }
      }),
      shareReplay(1)
    );

    this.refreshRequest = request;

    return request;
  }

  private scheduleRefresh(delay: number): void {
    if (this.refreshTimer !== null) {
      clearTimeout(this.refreshTimer);
    }

    this.refreshTimer = setTimeout(() => {
      this.restoreSession().subscribe();
    }, delay);
  }

  private handleSessionError(
    error: unknown,
    refreshToken: string
  ): void {
    if (this.getRefreshToken() !== refreshToken) {
      return;
    }

    if (
      error instanceof HttpErrorResponse &&
      (error.status === 400 ||
        error.status === 401 ||
        error.status === 403)
    ) {
      const wasLoggedIn = this.currentUser() !== null;

      this.clearSession();

      if (wasLoggedIn) {
        this.router.navigate(['/login']);
      }

      return;
    }

    this.scheduleRefresh(30000);
  }

  private getMyInfo(): Observable<CurrentUserData> {
    return this.http.get<CurrentUserData>(
      `${environment.apiHost}/api/auth/me`
    ).pipe(
      timeout(10000)
    );
  }


  // ===== Registration =====

  register(data: RegisterUserData): Observable<UserProfileData> {
    return this.http.post<UserProfileData>(
      `${environment.apiHost}/api/auth/signup`,
      data
    );
  }

  activateAccount(token: string): Observable<void> {
    return this.http.post<void>(
      `${environment.apiHost}/api/auth/activate`,
      { token }
    );
  }

  checkIdentifier(identifier: string): Observable<boolean> {
    return this.http.get<boolean>(
      `${environment.apiHost}/api/auth/check-identifier`,
      { params: { identifier } }
    );
  }


  // ===== Profile synchronization =====

  updateProfilePicture(profilePictureUrl: string | null): void {
    const user = this.currentUserState();

    if (user !== null) {
      this.currentUserState.set({
        ...user,
        profilePictureUrl: profilePictureUrl
      });
    }
  }


  // ===== Password management =====

  changePassword(data: ChangePasswordData): Observable<void> {
    return this.http.post<void>(
      `${environment.apiHost}/api/auth/change-password`,
      data
    );
  }
  forgotPassword(data: ForgotPasswordData): Observable<void> {
    return this.http.post<void>(
      `${environment.apiHost}/api/auth/forgot-password`,
      data
    );
  }

  resetPassword(
    token: string,
    data: ResetPasswordData
  ): Observable<void> {
    return this.http.post<void>(
      `${environment.apiHost}/api/auth/reset-password`,
      {
        token: token,
        newPassword: data.newPassword,
        confirmPassword: data.confirmPassword,
      }
    );
  }
}
