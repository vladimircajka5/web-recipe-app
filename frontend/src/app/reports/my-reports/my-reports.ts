import { DatePipe, TitleCasePipe } from '@angular/common';
import { Component, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ReportService } from '../report.service';

@Component({
  selector: 'app-my-reports',
  imports: [DatePipe, TitleCasePipe, RouterLink],
  templateUrl: './my-reports.html',
  styleUrl: './my-reports.css',
})
export class MyReports {
  readonly id = input.required<string>();

  private readonly reportService = inject(ReportService);
  private readonly page = signal(0);

  protected readonly reportsRequest = this.reportService.loadMyReports(this.page);

  protected goToPage(page: number): void {
    this.page.set(page);
  }
}