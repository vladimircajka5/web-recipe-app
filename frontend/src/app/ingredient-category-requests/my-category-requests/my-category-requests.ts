import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Paginator } from '../../shared/paginator/paginator';
import { IngredientCategoryRequestService } from '../ingredient-category-request-service';
import type { MyCategoryRequestsQuery } from '../ingredient-category-request-model';
import { CategoryRequestStatusPipe } from '../category-request-status.pipe';

@Component({
  selector: 'app-my-category-requests',
  imports: [DatePipe, CategoryRequestStatusPipe, RouterLink, Paginator],
  templateUrl: './my-category-requests.html',
  styleUrl: '../../reports/report-list.css',
})
export class MyCategoryRequests {
  readonly id = input.required<string>();

  private readonly requestService = inject(IngredientCategoryRequestService);

  protected readonly query = signal<MyCategoryRequestsQuery>({
    page: 0,
    size: 10,
  });

  protected readonly requests = this.requestService.loadMyRequests(this.query);

  protected readonly unauthorized = computed(() => {
    const error = this.requests.error();
    return error instanceof HttpErrorResponse && error.status === 401;
  });

  protected changePage(page: number): void {
    if (
      this.requests.isLoading() ||
      !this.requests.hasValue() ||
      page < 0 ||
      page >= this.requests.value().totalPages
    ) {
      return;
    }

    this.query.update((query) => ({ ...query, page }));
  }
}