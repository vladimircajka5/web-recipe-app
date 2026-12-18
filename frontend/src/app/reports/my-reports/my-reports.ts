import { DatePipe, TitleCasePipe } from '@angular/common';
import {
  afterNextRender,
  Component,
  DestroyRef,
  ElementRef,
  inject,
  input,
  signal,
  viewChild,
} from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import type { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';

import { ReportService } from '../report.service';
import type { MyReportsQuery, ReportStatus } from '../report.model';
import { Paginator } from '../../shared/paginator/paginator';

@Component({
  selector: 'app-my-reports',
  imports: [DatePipe, TitleCasePipe, RouterLink, Paginator],
  templateUrl: './my-reports.html',
  styleUrl: '../report-list.css',
})
export class MyReports {
  readonly id = input.required<string>();

  private readonly reportService = inject(ReportService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly selectedReportId = signal<number | null>(null);

  private readonly reportDialog = viewChild.required<ElementRef<HTMLDialogElement>>('reportDialog');

  protected readonly reportDetails = this.reportService.loadMyReport(this.selectedReportId);
  protected readonly withdrawingId = signal<number | null>(null);
  protected readonly withdrawalError = signal<string | null>(null);

  protected readonly statuses: readonly ReportStatus[] = [
    'NEW', 'ACCEPTED', 'REJECTED', 'WITHDRAWN',
  ];

  protected readonly query = signal<MyReportsQuery>({
    page: 0,
    status: null,
  });

  protected readonly reportsRequest = this.reportService.loadMyReports(this.query);
  
  constructor() {
    afterNextRender(() => {
      this.route.queryParamMap
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe((params) => {
          const value = params.get('reportId');
          const id = value !== null && /^[1-9]\d*$/.test(value) ? Number(value) : NaN;
          const selectedId = Number.isSafeInteger(id) ? id : null;
          const dialog = this.reportDialog().nativeElement;

          this.selectedReportId.set(selectedId);

          if (selectedId === null && dialog.open) {
            dialog.close();
          } else if (selectedId !== null && !dialog.open) {
            dialog.showModal();
          }
        });
    });
  }

  protected closeReportDetails(): void {
    if (this.selectedReportId() === null || this.reportDialog().nativeElement.open) {
      return;
    }

    this.selectedReportId.set(null);

    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { reportId: null },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }

  protected changeStatus(value: string): void {
    const status = this.statuses.find((option) => option === value) ?? null;
    this.query.set({ page: 0, status });
  }

  protected goToPage(page: number): void {
    this.query.update((query) => ({ ...query, page }));
  }

  protected withdrawReport(reportId: number): void {
    if (this.withdrawingId() !== null) {
      return;
    }

    this.withdrawingId.set(reportId);
    this.withdrawalError.set(null);

    this.reportService.withdrawReport(reportId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.withdrawingId.set(null)),
      )
      .subscribe({
        next: () => this.refreshAfterWithdrawal(),
        error: (error: HttpErrorResponse) => {
          if (error.status === 409 || error.status === 404) {
            this.withdrawalError.set('This report is no longer available to withdraw.');
            this.refreshAfterWithdrawal();
            return;
          }

          this.withdrawalError.set('Could not withdraw the report. Try again.');
        },
      });
  }

  private refreshAfterWithdrawal(): void {
    const { page, status } = this.query();

    if (status === 'NEW' && page > 0) {
      this.goToPage(0);
      return;
    }

    this.reportsRequest.reload();
  }
}