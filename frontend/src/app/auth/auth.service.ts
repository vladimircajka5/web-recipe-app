import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { RegisterUserData } from './auth.model';
import type { UserProfileData } from '../users/user.model';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly http = inject(HttpClient);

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
}