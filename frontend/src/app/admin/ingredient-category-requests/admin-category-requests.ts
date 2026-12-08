import { DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component,ElementRef,computed,inject,signal,viewChild, } from '@angular/core';
import { RouterLink } from '@angular/router';

import type { IngredientCategoryRequestStatus,
} from '../../ingredient-category-requests/ingredient-category-request-model';
import type { AdminIngredientCategoryRequestQuery,
} from './admin-ingredient-category-request.model';
import { AdminIngredientCategoryRequestService } from './admin-ingredient-category-request.service';

@Component({
  selector: 'app-admin-category-requests',
  imports: [RouterLink, DatePipe, TitleCasePipe],
  templateUrl: './admin-category-requests.html',
  styleUrl: './admin-category-requests.css',
})
export class AdminCategoryRequests {
  private readonly requestService =
    inject(AdminIngredientCategoryRequestService);

  private readonly requestDialog =
    viewChild.required<ElementRef<HTMLDialogElement>>('requestDialog');

  private readonly selectedRequestId = signal<number | null>(null);

  protected readonly pageSizes = [5, 10, 20, 50];
  protected readonly searchText = signal('');

  protected readonly statuses: {
    value: IngredientCategoryRequestStatus;
    label: string;
  }[] = [
    { value: 'PENDING', label: 'Pending' },
    { value: 'APPROVED', label: 'Approved' },
    { value: 'REJECTED', label: 'Rejected' },
  ];

  protected readonly columns: {
    value: AdminIngredientCategoryRequestQuery['sortBy'];
    label: string;
  }[] = [
    { value: 'id', label: 'ID' },
    { value: 'suggestedCategoryName', label: 'Suggested category' },
    { value: 'requester.username', label: 'Requester' },
    { value: 'createdAt', label: 'Submitted' },
    { value: 'status', label: 'Status' },
  ];

  protected readonly query = signal<AdminIngredientCategoryRequestQuery>({
    search: '',
    status: '',
    page: 0,
    size: 10,
    sortBy: 'createdAt',
    sortDirection: 'desc',
  });

  protected readonly request = this.requestService.loadPage(this.query);

  protected readonly result = computed(() =>
    this.request.hasValue() ? this.request.value() : null,
  );

  protected readonly detailsRequest =
    this.requestService.loadRequest(this.selectedRequestId);

  protected readonly detailNotFound = computed(() => {
    const error = this.detailsRequest.error();

    return error instanceof HttpErrorResponse && error.status === 404;
  });

  protected applySearch(event: Event): void {
    event.preventDefault();

    this.query.update((query) => ({
      ...query,
      search: this.searchText().trim(),
      page: 0,
    }));
  }

  protected changeStatus(value: string): void {
    const selected = this.statuses.find((status) => status.value === value);

    if (value !== '' && !selected) {
      return;
    }

    this.query.update((query) => ({
      ...query,
      status: selected?.value ?? '',
      page: 0,
    }));
  }

  protected changeSize(value: string): void {
    const size = Number(value);

    if (!this.pageSizes.includes(size)) {
      return;
    }

    this.query.update((query) => ({ ...query, size, page: 0 }));
  }

  protected sortBy(
    column: AdminIngredientCategoryRequestQuery['sortBy'],
  ): void {
    this.query.update((query) => ({
      ...query,
      sortBy: column,
      sortDirection:
        query.sortBy === column && query.sortDirection === 'asc'
          ? 'desc'
          : 'asc',
      page: 0,
    }));
  }

  protected sortState(
    column: AdminIngredientCategoryRequestQuery['sortBy'],
  ): 'none' | 'ascending' | 'descending' {
    const query = this.query();

    if (query.sortBy !== column) {
      return 'none';
    }

    return query.sortDirection === 'asc' ? 'ascending' : 'descending';
  }

  protected changePage(page: number): void {
    const result = this.result();

    if (
      !result ||
      this.request.isLoading() ||
      page < 0 ||
      page >= result.totalPages
    ) {
      return;
    }

    this.query.update((query) => ({ ...query, page }));
  }

  protected openDetails(id: number): void {
    this.selectedRequestId.set(id);
    this.requestDialog().nativeElement.showModal();
  }

  protected closeDetails(): void {
    this.requestDialog().nativeElement.close();
    this.selectedRequestId.set(null);
  }
}