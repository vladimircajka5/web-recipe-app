import { TitleCasePipe } from '@angular/common';
import { Pipe, type PipeTransform } from '@angular/core';

import {
  CATEGORY_REQUEST_STATUSES,
  type IngredientCategoryRequestStatus,
} from './ingredient-category-request-model';

@Pipe({
  name: 'categoryRequestStatus',
  standalone: true,
})
export class CategoryRequestStatusPipe implements PipeTransform {

  private readonly titleCase = new TitleCasePipe();

  transform(status: IngredientCategoryRequestStatus): string {
    const selected = CATEGORY_REQUEST_STATUSES.find(
      (item) => item.value === status,
    );

    return this.titleCase.transform(
      selected?.label ?? status.replaceAll('_', ' '),
    );
  }
}