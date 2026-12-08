import { DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { IngredientCategoryRequestService } from '../ingredient-category-request.service';

@Component({
  selector: 'app-category-request-detail',
  imports: [DatePipe, TitleCasePipe, RouterLink],
  templateUrl: './category-request-detail.html',
  styleUrl: './category-request-detail.css',
})
export class CategoryRequestDetail {
  readonly id = input.required<string>();

  private readonly requestService = inject(IngredientCategoryRequestService);

  private readonly requestId = computed(() => {
    const value = this.id();

    if (!/^[1-9]\d*$/.test(value)) {
      return null;
    }

    const id = Number(value);

    return Number.isSafeInteger(id) ? id : null;
  });

  protected readonly request =
    this.requestService.loadRequest(this.requestId);

  protected readonly notFound = computed(() => {
    const error = this.request.error();

    return (
      this.requestId() === null ||
      (error instanceof HttpErrorResponse && error.status === 404)
    );
  });

  protected readonly unauthorized = computed(() => {
    const error = this.request.error();

    return error instanceof HttpErrorResponse && error.status === 401;
  });
}