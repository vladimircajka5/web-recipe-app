import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, switchMap, tap, catchError, throwError } from 'rxjs';

import { environment } from '../../env/environment';
import type {
  RegisterUserData,
  LoginData,
  UserTokenState,
  CurrentUserData,
} from './auth.model';
import type { UserProfileData } from '../users/user.model';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly http = inject(HttpClient);

  private accessToken: string | null = null;

  private readonly currentUserState =
    signal<CurrentUserData | null>(null);

  readonly currentUser = this.currentUserState.asReadonly();

  login(data: LoginData): Observable<CurrentUserData> {

    this.accessToken = null;
    this.currentUserState.set(null);

    return this.http.post<UserTokenState>(
      `${environment.apiHost}/api/auth/login`,
      data
    ).pipe(
      switchMap((response) => {
        this.accessToken = response.accessToken;

        return this.getMyInfo();
      }),
      tap((user) => {
        this.currentUserState.set(user);
      }),
      catchError((error) => {
        this.accessToken = null;
        this.currentUserState.set(null);

        return throwError(() => error);
      })
    );
  }

  logout(): void {
    this.accessToken = null;
    this.currentUserState.set(null);
  }

  private getMyInfo(): Observable<CurrentUserData> {
    return this.http.get<CurrentUserData>(
      `${environment.apiHost}/api/auth/me`
    );
  }

  tokenIsPresent(): boolean {
    return this.accessToken !== null;
  }

  getToken(): string | null {
    return this.accessToken;
  }

  register(data: RegisterUserData): Observable<UserProfileData> {
    return this.http.post<UserProfileData>(
      `${environment.apiHost}/api/auth/signup`,
      data
    );
  }

  checkUsername(username: string): Observable<boolean> {
    return this.http.get<boolean>(
      `${environment.apiHost}/api/auth/check-username`,
      { params: { username } }
    );
  }

  checkEmail(email: string): Observable<boolean> {
    return this.http.get<boolean>(
      `${environment.apiHost}/api/auth/check-email`,
      { params: { email } }
    );
  }

  updateProfilePicture(profilePictureUrl: string | null): void {
    const user = this.currentUserState();

    if (user !== null) {
      this.currentUserState.set({
        ...user,
        profilePictureUrl: profilePictureUrl
      });
    }
  }
}