import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { PageResponse } from '../shared/page-response';

import type {
  AdminUserData,
  AdminUserQuery,
} from './admin-user.model';

@Injectable({ providedIn: 'root' })
export class AdminUserService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiHost}/api/admin/users`;

  loadUsers(query: Signal<AdminUserQuery>) {

    return httpResource<PageResponse<AdminUserData>>(() => {

      const { search, page } = query();

      return {
        url: this.apiUrl,
        params: {
          search,
          page,
        },
      };
    });
  }

  assignAdminRole(id: number): Observable<AdminUserData> {

    return this.http.patch<AdminUserData>(
      `${this.apiUrl}/${id}/role`,
      {}
    );
  }

  removeAdminRole(id: number): Observable<AdminUserData> {

    return this.http.delete<AdminUserData>(
      `${this.apiUrl}/${id}/role`
    );
  }
}