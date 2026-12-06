import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { CreateReportData, ReportDto, MyReportDto, ReportTargetType } from './report.model';
import { PageResponse } from "../shared/page-response"

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly http = inject(HttpClient);

  submitReport(
    targetType: ReportTargetType,
    targetId: number,
    data: CreateReportData,
  ): Observable<ReportDto> {
    const path = {
      RECIPE: `/api/recipes/${targetId}/reports`,
      PHOTO: `/api/recipes/${targetId}/photo/reports`,
      COMMENT: `/api/comments/${targetId}/reports`,
    }[targetType];

    return this.http.post<ReportDto>(`${environment.apiHost}${path}`, data);
  }

  loadMyReports(page: Signal<number>, size = 10) {
    return httpResource<PageResponse<MyReportDto>>(() => ({
        url: `${environment.apiHost}/api/reports/me`,
        params: { page: page(), size },
    }));
  }

  withdrawReport(reportId: number): Observable<void> {
    return this.http.patch<void>(
      `${environment.apiHost}/api/reports/${reportId}/withdraw`,
      null,
    );
  }
}