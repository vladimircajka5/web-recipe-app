import { DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component,ElementRef,computed,inject,signal,viewChild, DestroyRef, } from '@angular/core';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';

import type { IngredientCategoryRequestStatus,
} from '../../ingredient-category-requests/ingredient-category-request-model';
import type { AdminIngredientCategoryRequestQuery,
} from './admin-ingredient-category-request.model';
import { AdminIngredientCategoryRequestService } from './admin-ingredient-category-request.service';

type DecisionAction = 'approve' | 'reject';

@Component({
  selector: 'app-admin-category-requests',
  imports: [RouterLink, DatePipe, TitleCasePipe],
  templateUrl: './admin-category-requests.html',
  styleUrl: './admin-category-requests.css',
})
export class AdminCategoryRequests {

  private readonly destroyRef = inject(DestroyRef);

  protected readonly pending = signal(false);
  protected readonly confirmation = signal<DecisionAction | null>(null);
  protected readonly decisionError = signal<string | null>(null);
  protected readonly decisionMessage = signal<string | null>(null);

  private readonly requestService = inject(AdminIngredientCategoryRequestService);

  private readonly requestDialog = viewChild.required<ElementRef<HTMLDialogElement>>('requestDialog');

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
    { value: 'ALTERNATIVE_SUGGESTED', label: 'Alternative suggested' },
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
    if (this.pending()) {
      return;
    }

    this.confirmation.set(null);
    this.decisionError.set(null);
    this.decisionMessage.set(null);
    this.selectedRequestId.set(id);
    this.requestDialog().nativeElement.showModal();
  }

  protected closeDetails(): void {
    if (this.pending()) {
      return;
    }

    this.requestDialog().nativeElement.close();
    this.selectedRequestId.set(null);
    this.confirmation.set(null);
    this.decisionError.set(null);
    this.decisionMessage.set(null);
  }

  protected requestDecision(action: DecisionAction): void {
  if (
    this.pending() ||
    this.detailsRequest.isLoading() ||
    !this.detailsRequest.hasValue()
  ) {
    return;
  }

  if (this.detailsRequest.value().status !== 'PENDING') {
    return;
  }

    this.decisionError.set(null);
    this.decisionMessage.set(null);
    this.confirmation.set(action);
  }

  protected cancelDecision(): void {
    if (this.pending()) {
      return;
    }

    this.confirmation.set(null);
  }

  protected confirmDecision(): void {
    const action = this.confirmation();
    const id = this.selectedRequestId();

    if (
      !action ||
      id === null ||
      this.pending() ||
      this.detailsRequest.isLoading() ||
      !this.detailsRequest.hasValue()
    ) {
      return;
    }

    const details = this.detailsRequest.value();

    if (details.id !== id || details.status !== 'PENDING') {
      return;
    }

    this.pending.set(true);
    this.decisionError.set(null);
    this.decisionMessage.set(null);

    const operation = action === 'approve'
      ? this.requestService.approveRequest(id)
      : this.requestService.rejectRequest(id);

    operation
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pending.set(false)),
      )
      .subscribe({
        next: (saved) => {
          this.confirmation.set(null);

          this.decisionMessage.set(
            saved.status === 'APPROVED'
              ? `Request #${saved.id} was accepted. Category "${saved.createdCategoryName}" was created.`
              : `Request #${saved.id} was rejected.`,
          );

          this.detailsRequest.reload();
          this.refreshList();
        },
        error: (error: HttpErrorResponse) => {
          this.confirmation.set(null);

          if (error.status === 401) {
            this.decisionError.set('Sign in again to process this request.');
          } else if (error.status === 403) {
            this.decisionError.set(
              'You do not have permission to process this request.',
            );
          } else if (
            [404, 409].includes(error.status) &&
            typeof error.error?.message === 'string'
          ) {
            this.decisionError.set(error.error.message);
          } else {
            this.decisionError.set(
              'Could not save the decision. Reload the request before trying again.',
            );
          }

          this.detailsRequest.reload();
          this.refreshList();
        },
      });
  }

  private refreshList(): void {
    if (this.query().page === 0) {
      this.request.reload();
    } else {
      this.query.update((query) => ({ ...query, page: 0 }));
    }
  }
}