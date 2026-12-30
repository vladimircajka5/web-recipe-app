import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../../env/environment';
import type {
  IngredientCategoryRequestDto,
  SuggestAlternativeCategoryData,
} from '../../ingredient-category-requests/ingredient-category-request-model';
import type { PageResponse } from '../../shared/page-response';
import type { ClassificationData } from '../classification.model';
import type {
  AdminIngredientCategoryRequestQuery,
} from './admin-ingredient-category-request-model';

@Injectable({ providedIn: 'root' })
export class AdminIngredientCategoryRequestService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiHost}/api/admin/ingredient-category-requests`;

  private readonly categoriesUrl =
    `${environment.apiHost}/api/ingredient-categories`;


  // ===== Request retrieval =====

  loadPage(query: Signal<AdminIngredientCategoryRequestQuery>) {
    return httpResource<PageResponse<IngredientCategoryRequestDto>>(() => ({
      url: this.apiUrl,
      params: { ...query() },
    }));
  }

  loadRequest(requestId: Signal<number | null>) {
    return httpResource<IngredientCategoryRequestDto>(() => {
      const id = requestId();

      return id === null ? undefined : `${this.apiUrl}/${id}`;
    });
  }

  loadCategories() {
    return httpResource<ClassificationData[]>(
      () => this.categoriesUrl,
    );
  }


  // ===== Request decisions =====

  approveRequest(id: number): Observable<IngredientCategoryRequestDto> {
    return this.submitDecision(id, 'approve');
  }

  rejectRequest(id: number): Observable<IngredientCategoryRequestDto> {
    return this.submitDecision(id, 'reject');
  }

  suggestAlternative(
    id: number,
    data: SuggestAlternativeCategoryData,
  ): Observable<IngredientCategoryRequestDto> {
    return this.submitDecision(id, 'alternative', data);
  }


  // ===== Decision helpers =====

  private submitDecision(
    id: number,
    action: 'approve' | 'reject' | 'alternative',
    data: SuggestAlternativeCategoryData | null = null,
  ): Observable<IngredientCategoryRequestDto> {
    return this.http.patch<IngredientCategoryRequestDto>(
      `${this.apiUrl}/${id}/${action}`,
      data,
    );
  }
}