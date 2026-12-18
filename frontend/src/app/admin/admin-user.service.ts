import { HttpClient, httpResource, type HttpResourceRef } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { PageResponse } from '../shared/page-response';

import type { AdminUserData, AdminUserQuery } from './admin-user.model';

// Loads users and updates administrator roles.
@Injectable({ providedIn: 'root' })
export class AdminUserService {

  // ===== Dependencies =====

  private readonly http = inject(HttpClient);


  // ===== Configuration =====

  private readonly apiUrl = `${environment.apiHost}/api/admin/users`;


  // ===== User retrieval =====

  loadUsers(query: Signal<AdminUserQuery>): HttpResourceRef<PageResponse<AdminUserData> | undefined> {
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


  // ===== Administrator role management =====

  updateAdminRole(id: number, admin: boolean): Observable<AdminUserData> {
    return this.http.patch<AdminUserData>(`${this.apiUrl}/${id}/role`, {}, { params: { admin } });
  }
}
