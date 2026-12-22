import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { CreateReportData, ReportDto, MyReportDto, ReportTargetType, MyReportsQuery } from './report.model';
import { PageResponse } from "../shared/page-response"

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly http = inject(HttpClient);

  submitReport(
    targetType: ReportTargetType,
    targetId: number,
    data: CreateReportData,
    photoId: string | null = null,
  ): Observable<ReportDto> {
    const path = {
      RECIPE: `/api/recipes/${targetId}/reports`,
      PHOTO: photoId === null
        ? `/api/recipes/${targetId}/photo/reports`
        : `/api/recipes/${targetId}/photos/${photoId}/reports`,
      COMMENT: `/api/comments/${targetId}/reports`,
    }[targetType];

    return this.http.post<ReportDto>(`${environment.apiHost}${path}`, data);
  }

  loadMyReports(query: Signal<MyReportsQuery>, size = 10) {
    return httpResource<PageResponse<MyReportDto>>(() => {
      const { page, status } = query();
      const params: Record<string, string | number> = { page, size };

      if (status !== null) {
        params['status'] = status;
      }

      return {
        url: `${environment.apiHost}/api/reports/me`,
        params,
      };
    });
  }

  loadMyReport(reportId: Signal<number | null>) {
    return httpResource<MyReportDto>(() => {
      const id = reportId();

      if (id === null) {
        return undefined;
      }

      return `${environment.apiHost}/api/reports/me/${id}`;
    });
  }

  withdrawReport(reportId: number): Observable<void> {
    return this.http.patch<void>(
      `${environment.apiHost}/api/reports/${reportId}/withdraw`,
      null,
    );
  }
}