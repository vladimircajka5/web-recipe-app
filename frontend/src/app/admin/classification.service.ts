import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { PageResponse } from '../shared/page-response';
import type {
  ClassificationData,
  ClassificationGroup,
  ClassificationQuery,
  CreateClassificationData,
} from './classification.model';

@Injectable({ providedIn: 'root' })
export class ClassificationService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = `${environment.apiHost}/api`;


  // ===== Classification retrieval =====

  loadPage(
    group: Signal<ClassificationGroup>,
    query: Signal<ClassificationQuery>,
  ) {
    return httpResource<PageResponse<ClassificationData>>(() => ({
      url: `${this.apiUrl}/admin/${group()}`,
      params: { ...query() },
    }));
  }


  // ===== Classification management =====

  create(
    group: ClassificationGroup,
    data: CreateClassificationData,
  ): Observable<ClassificationData> {
    return this.http.post<ClassificationData>(
      `${this.apiUrl}/${group}`,
      data,
    );
  }

  update(
    group: ClassificationGroup,
    id: number,
    data: CreateClassificationData,
  ): Observable<ClassificationData> {
    return this.http.put<ClassificationData>(
      `${this.apiUrl}/${group}/${id}`,
      data,
    );
  }

  remove(
    group: ClassificationGroup,
    id: number,
  ): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${group}/${id}`);
  }
}