import { httpResource, HttpClient } from '@angular/common/http';
import { Injectable, type Signal, inject } from '@angular/core';

import { environment } from '../../../env/environment';
import type { PageResponse } from '../../shared/page-response';
import type {
  AdminReportDetailDto,
  AdminReportDto,
  AdminReportQuery,
} from './admin-report.model';

@Injectable({ providedIn: 'root' })
export class AdminReportService {
  private readonly baseUrl = `${environment.apiHost}/api/admin/reports`;
  private readonly http = inject(HttpClient);

  loadPage(query: Signal<AdminReportQuery>) {
    return httpResource<PageResponse<AdminReportDto>>(() => {
      const { status, page, size } = query();
      const params: Record<string, string | number> = { page, size };

      if (status !== null) {
        params['status'] = status;
      }

      return { url: this.baseUrl, params };
    });
  }

  loadReport(reportId: Signal<number | null>) {
    return httpResource<AdminReportDetailDto>(() => {
      const id = reportId();

      if (id === null) {
        return undefined;
      }

      return { url: `${this.baseUrl}/${id}` };
    });
  }

  acceptReport(id: number, removeContent: boolean) {
    return this.http.patch<AdminReportDto>(`${this.baseUrl}/${id}/accept`, {
      removeContent,
    });
  }

  rejectReport(id: number, rejectionReason: string) {
      return this.http.patch<AdminReportDto>(`${this.baseUrl}/${id}/reject`, {
        rejectionReason,
      });
    }
  }