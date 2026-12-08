import type { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormField, disabled, form, maxLength, required, validate, } from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import type { CreateIngredientCategoryRequestData, IngredientCategoryRequestDto,
} from '../ingredient-category-request-model';
import { IngredientCategoryRequestService } from '../ingredient-category-request.service';

@Component({
  selector: 'app-submit-category-request',
  imports: [FormField, RouterLink],
  templateUrl: './submit-category-request.html',
  styleUrl: './submit-category-request.css',
})
export class SubmitCategoryRequest {
  private readonly requestService = inject(IngredientCategoryRequestService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly pending = signal(false);
  protected readonly saveError = signal<string | null>(null);
  protected readonly savedRequest =
    signal<IngredientCategoryRequestDto | null>(null);

  private readonly model = signal({
    elementName: '',
    suggestedCategoryName: '',
    explanation: '',
  });

  protected readonly requestForm = form(this.model, (path) => {
    required(path.elementName, {
      message: 'An ingredient or element name is required.',
    });

    maxLength(path.elementName, 255, {
      message: 'Ingredient or element name must not exceed 255 characters.',
    });

    validate(path.elementName, ({ value }) => {
      if (value().length > 0 && value().trim().length === 0) {
        return {
          kind: 'blank',
          message: 'Ingredient or element name cannot contain only spaces.',
        };
      }

      return null;
    });

    required(path.suggestedCategoryName, {
      message: 'A suggested category name is required.',
    });

    maxLength(path.suggestedCategoryName, 255, {
      message: 'Suggested category name must not exceed 255 characters.',
    });

    validate(path.suggestedCategoryName, ({ value }) => {
      if (value().length > 0 && value().trim().length === 0) {
        return {
          kind: 'blank',
          message: 'Suggested category name cannot contain only spaces.',
        };
      }

      return null;
    });

    maxLength(path.explanation, 2000, {
      message: 'Explanation must not exceed 2000 characters.',
    });

    disabled(path.elementName, () => this.pending());
    disabled(path.suggestedCategoryName, () => this.pending());
    disabled(path.explanation, () => this.pending());
  });

  protected submit(event: Event): void {
    event.preventDefault();

    if (this.pending() || this.savedRequest()) {
      return;
    }

    this.requestForm.elementName().markAsTouched();
    this.requestForm.suggestedCategoryName().markAsTouched();
    this.requestForm.explanation().markAsTouched();

    if (!this.requestForm().valid()) {
      return;
    }

    const values = this.model();

    const data: CreateIngredientCategoryRequestData = {
      elementName: values.elementName.trim(),
      suggestedCategoryName: values.suggestedCategoryName.trim(),
      explanation: values.explanation.trim() || null,
    };

    this.saveError.set(null);
    this.pending.set(true);

    this.requestService
      .submitRequest(data)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pending.set(false)),
      )
      .subscribe({
        next: (saved) => {
          this.savedRequest.set(saved);
        },
        error: (error: HttpErrorResponse) => {
          if (error.status === 401) {
            this.saveError.set('Sign in again to submit a category request.');
          } else if (
            error.status === 400 &&
            typeof error.error?.message === 'string'
          ) {
            this.saveError.set(error.error.message);
          } else {
            this.saveError.set(
              'Could not submit the category request. Please try again.',
            );
          }
        },
      });
  }
}