import { DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component,ElementRef,computed,inject,signal,viewChild, DestroyRef, afterNextRender } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, type Observable } from 'rxjs';
import { FormField, disabled, form, maxLength, required, } from '@angular/forms/signals';

import type { IngredientCategoryRequestDto, IngredientCategoryRequestStatus, 
} from '../../ingredient-category-requests/ingredient-category-request-model';
import type { AdminIngredientCategoryRequestQuery, } from './admin-ingredient-category-request.model';
import { AdminIngredientCategoryRequestService } from './admin-ingredient-category-request.service';
import { Paginator } from '../../shared/paginator/paginator';

type DecisionAction = 'approve' | 'reject' | 'alternative';

@Component({
  selector: 'app-admin-category-requests',
  imports: [RouterLink, DatePipe, TitleCasePipe, FormField, Paginator],
  templateUrl: './admin-category-requests.html',
  styleUrls: [
    '../admin-management.css',
    '../admin-table.css',
    './admin-category-requests.css',
  ],
})
export class AdminCategoryRequests {

  private readonly destroyRef = inject(DestroyRef);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly pending = signal(false);
  protected readonly confirmation = signal<DecisionAction | null>(null);
  protected readonly decisionError = signal<string | null>(null);
  protected readonly decisionMessage = signal<string | null>(null);

  private readonly requestService = inject(AdminIngredientCategoryRequestService);

  protected readonly categoriesRequest = this.requestService.loadCategories();

  protected readonly canSuggestAlternative = computed(() =>
    !this.categoriesRequest.isLoading() &&
    !this.categoriesRequest.error() &&
    this.categoriesRequest.hasValue() &&
    this.categoriesRequest.value().length > 0,
  );

  private readonly alternativeModel = signal({
    categoryId: '',
    comment: '',
  });

  protected readonly alternativeForm = form(this.alternativeModel, 
    (path)=> {
      required(path.categoryId, {message: 'Chose an existing category.',});
      maxLength(path.comment, 2000, {message: 'Comment must not exceed 2000 characters.',});
      disabled(path.categoryId, () => this.pending() || this.categoriesRequest.isLoading(),);
      disabled(path.comment, () => this.pending());
  });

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

  constructor() {
    afterNextRender(() => {
      this.route.queryParamMap
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe((params) => {
          const value = params.get('requestId');

          if (value === null) {
            if (this.requestDialog().nativeElement.open) {
              this.closeDetails();
            }
            return;
          }

          if (!/^[1-9]\d*$/.test(value)) {
            return;
          }

          const id = Number(value);

          if (!Number.isSafeInteger(id)) {
            return;
          }

          this.openDetails(id);
        });
    });
  }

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
    this.alternativeForm().reset({ categoryId: '', comment: '' });
    this.decisionError.set(null);
    this.decisionMessage.set(null);
    this.selectedRequestId.set(id);

    const dialog = this.requestDialog().nativeElement;

    if (!dialog.open) {
      dialog.showModal();
    }
  }

  protected closeDetails(): void {
    if (this.pending()) {
      return;
    }

    this.requestDialog().nativeElement.close();
    this.selectedRequestId.set(null);
    this.confirmation.set(null);
    this.alternativeForm().reset({ categoryId: '', comment: '' });
    this.decisionError.set(null);
    this.decisionMessage.set(null);

    if (this.route.snapshot.queryParamMap.has('requestId')) {
      void this.router.navigate([], {
        relativeTo: this.route,
        queryParams: { requestId: null },
        queryParamsHandling: 'merge',
        replaceUrl: true,
      });
    }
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

    if (action === 'alternative') {
      this.alternativeForm().reset({ categoryId: '', comment: '' });
      this.categoriesRequest.reload();
    }

    this.confirmation.set(action);
  }

  protected cancelDecision(): void {
    if (this.pending()) {
      return;
    }

    this.confirmation.set(null);
  }

  protected confirmDecision(event: Event): void {
    event.preventDefault();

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

    let operation: Observable<IngredientCategoryRequestDto>;

  if (action === 'alternative') {
    this.alternativeForm.categoryId().markAsTouched();
    this.alternativeForm.comment().markAsTouched();

    if (
      !this.alternativeForm().valid() ||
      !this.canSuggestAlternative() ||
      !this.categoriesRequest.hasValue()
    ) {
      return;
    }

    const values = this.alternativeModel();

    const category = this.categoriesRequest.value().find(
      (item) => String(item.id) === values.categoryId,
    );

    if (!category) {
      this.decisionError.set(
        'The selected category is no longer available. Choose another category.',
      );
      this.categoriesRequest.reload();
      return;
    }

      operation = this.requestService.suggestAlternative(id, {
        categoryId: category.id,
        comment: values.comment.trim() || null,
      });
    } else {
      operation = action === 'approve'
        ? this.requestService.approveRequest(id)
        : this.requestService.rejectRequest(id);
    }

    this.pending.set(true);
    this.decisionError.set(null);
    this.decisionMessage.set(null);

    operation
    .pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.pending.set(false)),
    )
    .subscribe({
      next: (saved) => {
        this.confirmation.set(null);

        if (saved.status === 'APPROVED') {
          this.decisionMessage.set(
            `Request #${saved.id} was accepted. Category "${saved.createdCategoryName}" was created.`,
          );
        } else if (saved.status === 'REJECTED') {
          this.decisionMessage.set(
            `Request #${saved.id} was rejected.`,
          );
        } else if (saved.status === 'ALTERNATIVE_SUGGESTED') {
          this.decisionMessage.set(
            `Alternative category "${saved.alternativeCategoryName}" was suggested.`,
          );
        } else {
          this.decisionMessage.set('The request was updated.');
        }

        this.detailsRequest.reload();
        this.refreshList();
      },
      error: (error: HttpErrorResponse) => {
        if (action !== 'alternative') {
          this.confirmation.set(null);
        }

        if (error.status === 401) {
          this.decisionError.set('Sign in again to process this request.');
        } else if (error.status === 403) {
          this.decisionError.set(
            'You do not have permission to process this request.',
          );
        } else if (
          [400, 404, 409].includes(error.status) &&
          typeof error.error?.message === 'string'
        ) {
          this.decisionError.set(error.error.message);
        } else {
          this.decisionError.set(
            'Could not save the decision. Reload the request before trying again.',
          );
        }

        if (action === 'alternative' && error.status === 409) {
          this.categoriesRequest.reload();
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