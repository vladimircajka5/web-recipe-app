import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import { AuthService } from '../auth/auth.service';
import type { PageResponse } from '../shared/page-response';
import type { NotificationData, NotificationQuery, } from './notification.model';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly http = inject(HttpClient);
  private readonly authService = inject(AuthService);

  loadPage(query: Signal<NotificationQuery>) {
    return httpResource<PageResponse<NotificationData>>(() => {
      if (!this.authService.currentUser()) {
        return undefined;
      }

      const { page, size } = query();

      return {
        url: `${environment.apiHost}/api/notifications`,
        params: {
          page,
          size,
        },
      };
    });
  }

  updateReadStatus(
    notificationId: number,
    read: boolean,
  ): Observable<NotificationData> {
    return this.http.patch<NotificationData>(
      `${environment.apiHost}/api/notifications/${notificationId}/read`,
      { read },
    );
  }
}