import { Component, inject, output, signal } from '@angular/core';
import {
  FormField,
  form,
  maxLength,
  validate,
} from '@angular/forms/signals';

import { RecipeService } from '../recipe.service';
import type { RecipeMapFilters } from '../recipe.model';

interface MapFilterFormData {
  dishTypeId: string;
  mealTypeId: string;
  country: string;
  region: string;
  minPreparationTime: number | null;
  maxPreparationTime: number | null;
  minRating: string;
}

@Component({
  selector: 'app-recipe-map-filters',
  imports: [FormField],
  templateUrl: './recipe-map-filters.html',
  styleUrl: './recipe-map-filters.css',
})
export class RecipeMapFilterControls {
  private readonly recipeService = inject(RecipeService);

  readonly filtersApplied = output<RecipeMapFilters>();

  protected readonly dishTypes = this.recipeService.loadDishTypes();
  protected readonly mealTypes = this.recipeService.loadMealTypes();

  protected readonly ratings = [1, 2, 3, 4, 5];

  private readonly model = signal<MapFilterFormData>(
    this.emptyFilters(),
  );

  protected readonly filterForm = form(this.model, (path) => {
    maxLength(path.country, 255, {
      message: 'Country must not exceed 255 characters.',
    });

    maxLength(path.region, 255, {
      message: 'Region must not exceed 255 characters.',
    });

    validate(path.minPreparationTime, ({ value }) => {
      const minutes = value();

      if (
        minutes !== null &&
        (!Number.isInteger(minutes) || minutes < 1)
      ) {
        return {
          kind: 'invalidMinTime',
          message: 'Minimum preparation time must be a positive integer.',
        };
      }

      return null;
    });

    validate(path.maxPreparationTime, ({ value, valueOf }) => {
      const maximum = value();
      const minimum = valueOf(path.minPreparationTime);

      if (
        maximum !== null &&
        (!Number.isInteger(maximum) || maximum < 1)
      ) {
        return {
          kind: 'invalidMaxTime',
          message: 'Maximum preparation time must be a positive integer.',
        };
      }

      if (
        minimum !== null &&
        maximum !== null &&
        minimum > maximum
      ) {
        return {
          kind: 'invalidTimeRange',
          message: 'Minimum time cannot exceed maximum time.',
        };
      }

      return null;
    });
  });

  protected applyFilters(event: Event): void {
    event.preventDefault();

    this.filterForm.country().markAsTouched();
    this.filterForm.region().markAsTouched();
    this.filterForm.minPreparationTime().markAsTouched();
    this.filterForm.maxPreparationTime().markAsTouched();

    if (!this.filterForm().valid()) {
      return;
    }

    const values = this.model();

    const filters: RecipeMapFilters = {
      ...(values.dishTypeId && {
        dishTypeId: Number(values.dishTypeId),
      }),
      ...(values.mealTypeId && {
        mealTypeId: Number(values.mealTypeId),
      }),
      ...(values.country.trim() && {
        country: values.country.trim(),
      }),
      ...(values.region.trim() && {
        region: values.region.trim(),
      }),
      ...(values.minPreparationTime !== null && {
        minPreparationTime: values.minPreparationTime,
      }),
      ...(values.maxPreparationTime !== null && {
        maxPreparationTime: values.maxPreparationTime,
      }),
      ...(values.minRating && {
        minRating: Number(values.minRating),
      }),
    };

    this.filtersApplied.emit(filters);
  }

  protected clearFilters(): void {
    this.filterForm().reset(this.emptyFilters());
    this.filtersApplied.emit({});
  }

  protected retryClassifications(): void {
    if (this.dishTypes.error()) {
      this.dishTypes.reload();
    }

    if (this.mealTypes.error()) {
      this.mealTypes.reload();
    }
  }

  private emptyFilters(): MapFilterFormData {
    return {
      dishTypeId: '',
      mealTypeId: '',
      country: '',
      region: '',
      minPreparationTime: null,
      maxPreparationTime: null,
      minRating: '',
    };
  }
}