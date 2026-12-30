import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component,ElementRef,computed,inject,signal,viewChild, DestroyRef, afterNextRender } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, type Observable } from 'rxjs';
import { FormField, disabled, form, maxLength, required, } from '@angular/forms/signals';
import { CATEGORY_REQUEST_STATUSES,type IngredientCategoryRequestDto,
} from '../../ingredient-category-requests/ingredient-category-request-model';
import type { AdminIngredientCategoryRequestQuery, } from './admin-ingredient-category-request-model';
import { AdminIngredientCategoryRequestService } from './admin-ingredient-category-request-service';
import { Paginator } from '../../shared/paginator/paginator';
import { CategoryRequestStatusPipe } from '../../ingredient-category-requests/category-request-status.pipe';

type DecisionAction = 'approve' | 'reject' | 'alternative';

@Component({
  selector: 'app-admin-category-requests',
  imports: [
    RouterLink, 
    DatePipe,   
    CategoryRequestStatusPipe,
    FormField, 
    Paginator,
  ],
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

  protected readonly statuses = CATEGORY_REQUEST_STATUSES;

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
    this.clearDecisionMessages();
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
    this.clearDecisionMessages();

    if (this.route.snapshot.queryParamMap.has('requestId')) {
      void this.router.navigate([], {
        relativeTo: this.route,
        queryParams: { requestId: null },
        queryParamsHandling: 'merge',
        replaceUrl: true,
      });
    }
  }

    // ===== Request decisions =====

  protected requestDecision(action: DecisionAction): void {
    if (this.getPendingRequestId() === null) {
      return;
    }

    this.clearDecisionMessages();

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
    const id = this.getPendingRequestId();

    if (!action || id === null) {
      return;
    }

    const operation = this.createDecisionOperation(id, action);

    if (!operation) {
      return;
    }

    this.pending.set(true);
    this.clearDecisionMessages();

    operation
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pending.set(false)),
      )
      .subscribe({
        next: (saved) => {
          this.confirmation.set(null);
          this.decisionMessage.set(this.getDecisionMessage(saved));
          this.refreshRequests();
        },
        error: (error: HttpErrorResponse) => {
          this.handleDecisionError(error, action);
        },
      });
  }


  // ===== Decision validation =====

  private getPendingRequestId(): number | null {
    const id = this.selectedRequestId();

    if (
      id === null ||
      this.pending() ||
      this.detailsRequest.isLoading() ||
      !this.detailsRequest.hasValue()
    ) {
      return null;
    }

    const details = this.detailsRequest.value();

    return details.id === id && details.status === 'PENDING'
      ? id
      : null;
  }


  // ===== Decision operations =====

  private createDecisionOperation(
    id: number,
    action: DecisionAction,
  ): Observable<IngredientCategoryRequestDto> | null {
    switch (action) {
      case 'approve':
        return this.requestService.approveRequest(id);

      case 'reject':
        return this.requestService.rejectRequest(id);

      case 'alternative':
        return this.createAlternativeOperation(id);
    }
  }

  private createAlternativeOperation(
    id: number,
  ): Observable<IngredientCategoryRequestDto> | null {
    this.alternativeForm.categoryId().markAsTouched();
    this.alternativeForm.comment().markAsTouched();

    if (
      !this.alternativeForm().valid() ||
      !this.canSuggestAlternative() ||
      !this.categoriesRequest.hasValue()
    ) {
      return null;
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
      return null;
    }

    return this.requestService.suggestAlternative(id, {
      categoryId: category.id,
      comment: values.comment.trim() || null,
    });
  }


  // ===== Decision feedback =====

  private getDecisionMessage(
    saved: IngredientCategoryRequestDto,
  ): string {
    switch (saved.status) {
      case 'APPROVED':
        return `Request #${saved.id} was accepted. Category "${saved.createdCategoryName}" was created.`;

      case 'REJECTED':
        return `Request #${saved.id} was rejected.`;

      case 'ALTERNATIVE_SUGGESTED':
        return `Alternative category "${saved.alternativeCategoryName}" was suggested.`;

      default:
        return 'The request was updated.';
    }
  }

  private handleDecisionError(
    error: HttpErrorResponse,
    action: DecisionAction,
  ): void {
    if (action !== 'alternative') {
      this.confirmation.set(null);
    }

    if (error.status === 401) {
      this.decisionError.set(
        'Sign in again to process this request.',
      );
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

    this.refreshRequests();
  }


  // ===== Decision helpers =====

  private clearDecisionMessages(): void {
    this.decisionError.set(null);
    this.decisionMessage.set(null);
  }

  private refreshRequests(): void {
    this.detailsRequest.reload();
    this.refreshList();
  }

  private refreshList(): void {
    if (this.query().page === 0) {
      this.request.reload();
    } else {
      this.query.update((query) => ({ ...query, page: 0 }));
    }
  }
}