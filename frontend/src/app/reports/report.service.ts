import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { CreateReportData, ReportDto, MyReportDto } from './report.model';
import { PageResponse } from "../shared/page-response"

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly http = inject(HttpClient);

  submitRecipeReport(recipeId: number, data: CreateReportData): Observable<ReportDto> {
    return this.http.post<ReportDto>(
      `${environment.apiHost}/api/recipes/${recipeId}/reports`,
      data,
    );
  }

  submitRecipePhotoReport(recipeId: number, data: CreateReportData): Observable<ReportDto> {
    return this.http.post<ReportDto>(
      `${environment.apiHost}/api/recipes/${recipeId}/photo/reports`,
      data,
    );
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