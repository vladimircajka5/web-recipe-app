import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { PageResponse } from '../shared/page-response';
import type {
  CreateIngredientCategoryRequestData,
  IngredientCategoryRequestDto,
  MyCategoryRequestsQuery,
} from './ingredient-category-request-model';

@Injectable({ providedIn: 'root' })
export class IngredientCategoryRequestService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiHost}/api/ingredient-category-requests`;


  // ===== Request submission =====

  submitRequest(
    data: CreateIngredientCategoryRequestData,
  ): Observable<IngredientCategoryRequestDto> {
    return this.http.post<IngredientCategoryRequestDto>(
      this.apiUrl,
      data,
    );
  }


  // ===== Request retrieval =====

  loadRequest(requestId: Signal<number | null>) {
    return httpResource<IngredientCategoryRequestDto>(() => {
      const id = requestId();

      return id === null ? undefined : `${this.apiUrl}/${id}`;
    });
  }

  loadMyRequests(query: Signal<MyCategoryRequestsQuery>) {
    return httpResource<PageResponse<IngredientCategoryRequestDto>>(() => ({
      url: this.apiUrl,
      params: { ...query() },
    }));
  }
}