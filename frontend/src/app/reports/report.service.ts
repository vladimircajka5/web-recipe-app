import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { CreateReportData, ReportDto } from './report.model';

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly http = inject(HttpClient);

  submitRecipeReport(recipeId: number, data: CreateReportData): Observable<ReportDto> {
    return this.http.post<ReportDto>(
      `${environment.apiHost}/api/recipes/${recipeId}/reports`,
      data,
    );
  }
}