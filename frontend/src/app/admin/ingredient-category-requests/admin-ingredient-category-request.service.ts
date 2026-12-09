import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../../env/environment';
import type { IngredientCategoryRequestDto, SuggestAlternativeCategoryData,
} from '../../ingredient-category-requests/ingredient-category-request-model';
import type { PageResponse } from '../../shared/page-response';
import type { AdminIngredientCategoryRequestQuery, } from './admin-ingredient-category-request.model';
import type { ClassificationData } from '../classification.model';

@Injectable({ providedIn: 'root' })
export class AdminIngredientCategoryRequestService {
  
    private readonly http = inject(HttpClient);

    loadPage(query: Signal<AdminIngredientCategoryRequestQuery>) {
        return httpResource<PageResponse<IngredientCategoryRequestDto>>(() => {
        const parameters = query();

        return {
            url: `${environment.apiHost}/api/admin/ingredient-category-requests`,
            params: {
            search: parameters.search,
            status: parameters.status,
            page: parameters.page,
            size: parameters.size,
            sortBy: parameters.sortBy,
            sortDirection: parameters.sortDirection,
            },
        };
        });
    }

    loadRequest(requestId: Signal<number | null>) {
        return httpResource<IngredientCategoryRequestDto>(() => {
        const id = requestId();

        if (id === null) {
            return undefined;
        }

        return {
            url: `${environment.apiHost}/api/admin/ingredient-category-requests/${id}`,
        };
        });
    }

    approveRequest(id: number): Observable<IngredientCategoryRequestDto> {
        return this.http.patch<IngredientCategoryRequestDto>(
            `${environment.apiHost}/api/admin/ingredient-category-requests/${id}/approve`,
            null,
        );
    }

    rejectRequest(id: number): Observable<IngredientCategoryRequestDto> {
        return this.http.patch<IngredientCategoryRequestDto>(
            `${environment.apiHost}/api/admin/ingredient-category-requests/${id}/reject`,
            null,
        );
    }

    loadCategories() {
        return httpResource<ClassificationData[]>(
            () => `${environment.apiHost}/api/ingredient-categories`,
        );
    }

    suggestAlternative(
        id: number,
        data: SuggestAlternativeCategoryData,
    ): Observable<IngredientCategoryRequestDto> {
        return this.http.patch<IngredientCategoryRequestDto>(
            `${environment.apiHost}/api/admin/ingredient-category-requests/${id}/alternative`,
            data,
        );
    }
}