import { DatePipe, TitleCasePipe } from '@angular/common';
import { Component, inject, input, signal, DestroyRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import type { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';

import { ReportService } from '../report.service';

@Component({
  selector: 'app-my-reports',
  imports: [DatePipe, TitleCasePipe, RouterLink],
  templateUrl: './my-reports.html',
  styleUrl: '../report-list.css',
})
export class MyReports {
  readonly id = input.required<string>();

  private readonly reportService = inject(ReportService);
  private readonly destroyRef = inject(DestroyRef);
protected readonly withdrawingId = signal<number | null>(null);
protected readonly withdrawalError = signal<string | null>(null);
  private readonly page = signal(0);

  protected readonly reportsRequest = this.reportService.loadMyReports(this.page);

  protected goToPage(page: number): void {
    this.page.set(page);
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
      next: () => this.reportsRequest.reload(),
      error: (error: HttpErrorResponse) => {
        if (error.status === 409 || error.status === 404) {
          this.withdrawalError.set('This report is no longer available to withdraw.');
          this.reportsRequest.reload();
          return;
        }

        this.withdrawalError.set('Could not withdraw the report. Try again.');
      },
    });
  }
}