import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { CreateIngredientCategoryRequestData, IngredientCategoryRequestDto } from './ingredient-category-request-model';
import type { PageResponse } from '../shared/page-response';
import type { MyCategoryRequestsQuery } from './ingredient-category-request-model';

@Injectable({ providedIn: 'root' })
export class IngredientCategoryRequestService {
  private readonly http = inject(HttpClient);

  submitRequest(
    data: CreateIngredientCategoryRequestData,
  ): Observable<IngredientCategoryRequestDto> {
    return this.http.post<IngredientCategoryRequestDto>(
      `${environment.apiHost}/api/ingredient-category-requests`,
      data,
    );
  }

  loadRequest(requestId: Signal<number | null>) {
    return httpResource<IngredientCategoryRequestDto>(() => {
      const id = requestId();

      if (id === null) {
        return undefined;
      }

      return {
        url: `${environment.apiHost}/api/ingredient-category-requests/${id}`,
      };
    });
  }

  loadMyRequests(query: Signal<MyCategoryRequestsQuery>) {
    return httpResource<PageResponse<IngredientCategoryRequestDto>>(() => {
      const { page, size } = query();

      return {
        url: `${environment.apiHost}/api/ingredient-category-requests`,
        params: { page, size },
      };
    });
  }
}