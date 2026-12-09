import { DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, computed, inject, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';

import type { ReportStatus } from '../../reports/report.model';
import type { AdminReportQuery } from './admin-report.model';
import { AdminReportService } from './admin-report.service';

@Component({
  selector: 'app-admin-content-reports',
  imports: [DatePipe, TitleCasePipe, RouterLink],
  templateUrl: './admin-content-reports.html',
  styleUrls: ['../../reports/report-list.css', './admin-content-reports.css'],
})
export class AdminContentReports {
  private readonly reportService = inject(AdminReportService);
  private readonly reportDialog = viewChild.required<ElementRef<HTMLDialogElement>>('reportDialog');

  private readonly selectedReportId = signal<number | null>(null);

  protected readonly statuses: readonly ReportStatus[] = ['NEW', 'WITHDRAWN'];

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
  }

}