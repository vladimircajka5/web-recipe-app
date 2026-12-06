import type { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormField, form, validate } from '@angular/forms/signals';
import { finalize } from 'rxjs';
import { NgTemplateOutlet } from '@angular/common';

import { ReportService } from '../report.service';

@Component({
  selector: 'app-report-recipe',
  imports: [FormField, NgTemplateOutlet],
  templateUrl: './report-recipe.html',
  styleUrl: './report-recipe.css',
})
export class ReportRecipe {
  readonly recipeId = input.required<number>();
  readonly targetType = input<'RECIPE' | 'PHOTO'>('RECIPE');

  private readonly reportService = inject(ReportService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly model = signal({ reason: '' });

  protected readonly reportForm = form(this.model, (path) => {
    validate(path.reason, ({ value }) =>
      value().trim() ? null : { kind: 'blank', message: 'Enter a reason.' },
    );
  });

  protected readonly pending = signal(false);
  protected readonly submitted = signal(false);
  protected readonly saveError = signal<string | null>(null);

  protected submit(event: Event): void {
    event.preventDefault();

    if (!this.reportForm().valid() || this.pending() || this.submitted()) {
      return;
    }

    this.pending.set(true);
    this.saveError.set(null);

    const data = { reason: this.model().reason.trim() };
    const isPhoto = this.targetType() === 'PHOTO';

    const submission = isPhoto
      ? this.reportService.submitRecipePhotoReport(this.recipeId(), data)
      : this.reportService.submitRecipeReport(this.recipeId(), data);

    submission
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pending.set(false)),
      )
      .subscribe({
        next: () => this.submitted.set(true),
        error: (error: HttpErrorResponse) => {
          if (error.status === 409) {
            this.saveError.set(
              isPhoto ? 'You have already reported this photo.' : 'You have already reported this recipe.',
            );
          } else if (error.status === 401) {
            this.saveError.set('Sign in again to submit a report.');
          } else {
            this.saveError.set('Could not submit the report. Try again.');
          }
        },
      });
  }
}