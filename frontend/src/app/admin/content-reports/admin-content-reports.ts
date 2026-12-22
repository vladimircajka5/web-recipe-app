import { DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, DestroyRef, computed, inject, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';

import type { ReportStatus } from '../../reports/report.model';
import type { AdminReportQuery } from './admin-report.model';
import { AdminReportService } from './admin-report.service';
import { Paginator } from '../../shared/paginator/paginator';

@Component({
  selector: 'app-admin-content-reports',
  imports: [DatePipe, TitleCasePipe, RouterLink, Paginator],
  templateUrl: './admin-content-reports.html',
  styleUrls: ['../../reports/report-list.css', './admin-content-reports.css'],
})
export class AdminContentReports {
  private readonly reportService = inject(AdminReportService);
  private readonly reportDialog = viewChild.required<ElementRef<HTMLDialogElement>>('reportDialog');

  private readonly selectedReportId = signal<number | null>(null);

  private readonly destroyRef = inject(DestroyRef);

  protected readonly decision = signal<'accept' | 'reject' | null>(null);
  protected readonly rejectionReason = signal('');
  protected readonly removeContent = signal(false);
  protected readonly decisionPending = signal(false);
  protected readonly decisionError = signal<string | null>(null);

  protected readonly statuses: readonly ReportStatus[] = ['NEW', 'ACCEPTED', 'REJECTED', 'WITHDRAWN',];

  protected readonly query = signal<AdminReportQuery>({
    status: null,
    page: 0,
    size: 10,
  });

  protected readonly reportsRequest = this.reportService.loadPage(this.query);

  protected readonly detailRequest = this.reportService.loadReport(this.selectedReportId);

  protected readonly reportNotFound = computed(() => {
    const error = this.detailRequest.error();
    return error instanceof HttpErrorResponse && error.status === 404;
    });

  protected changeStatus(value: string): void {
    const status = this.statuses.find((option) => option === value) ?? null;
    this.query.update((query) => ({ ...query, status, page: 0 }));
  }

  protected goToPage(page: number): void {
    this.query.update((query) => ({ ...query, page }));
  }

  protected openReport(id: number): void {
    this.selectedReportId.set(id);
    this.reportDialog().nativeElement.showModal();
  }

  protected clearSelectedReport(): void {
  this.selectedReportId.set(null);
  this.cancelDecision();
}

protected cancelDecision(): void {
  this.decision.set(null);
  this.rejectionReason.set('');
  this.decisionError.set(null);
  this.removeContent.set(false);
}

protected preventCloseWhileSaving(event: Event): void {
  if (this.decisionPending()) {
    event.preventDefault();
  }
}

protected confirmDecision(): void {
  const id = this.selectedReportId();
  const action = this.decision();
  const reason = this.rejectionReason().trim();

  if (id === null || action === null || this.decisionPending()) {
    return;
  }

  if (action === 'reject' && !reason) {
    return;
  }

  this.decisionPending.set(true);
  this.decisionError.set(null);

  const request = action === 'accept'
  ? this.reportService.acceptReport(id, this.removeContent())
  : this.reportService.rejectReport(id, reason);

  request.pipe(
    takeUntilDestroyed(this.destroyRef),
    finalize(() => this.decisionPending.set(false)),
  ).subscribe({
    next: () => {
      this.cancelDecision();
      this.refreshReportsAfterDecision();
    },
    error: (error: HttpErrorResponse) => {
      if (error.status === 409 || error.status === 404) {
        this.cancelDecision();
        this.decisionError.set('This report is no longer available for a decision.');
        this.refreshReportsAfterDecision();
        return;
      }

      this.decisionError.set('Could not save the decision. Try again.');
    },
  });
}

private refreshReportsAfterDecision(): void {
  this.detailRequest.reload();

  const { status, page } = this.query();
  if (status === 'NEW' && page > 0) {
    this.goToPage(0);
  } else {
    this.reportsRequest.reload();
  }
}

}