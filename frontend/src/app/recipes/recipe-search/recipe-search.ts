import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { debounce, of, Subject, timer } from 'rxjs';
import { Paginator } from '../../shared/paginator/paginator';
import { RecipeCard } from '../../shared/recipe-card/recipe-card';
import { SearchField } from '../../shared/search-field/search-field';
import { PREPARATION_TYPES } from '../recipe.model';
import type { RecipeSearchQuery } from '../recipe.model';
import { RecipeService } from '../recipe.service';
import { IngredientService } from '../../ingredients/ingredient.service';

type TimeBound = 'minPreparationTime' | 'maxPreparationTime';

interface TimeInput {
  value: string;
  unit: 'minutes' | 'hours';
}

const emptyTimeRange: Record<TimeBound, TimeInput> = {
  minPreparationTime: { value: '', unit: 'minutes' },
  maxPreparationTime: { value: '', unit: 'minutes' },
};

@Component({
  selector: 'app-recipe-search',
  imports: [RecipeCard, Paginator, SearchField],
  templateUrl: './recipe-search.html',
  styleUrls: ['../../shared/checkbox-options.css', './recipe-search.css'],
})
export class RecipeSearch {
  private readonly recipeService = inject(RecipeService);
  private readonly searchNameChanges = new Subject<string>();
  protected readonly query = signal<RecipeSearchQuery>({ name: '', page: 0 });
  protected readonly categoryFilters = [
    { key: 'dishTypeId', label: 'Dish type', options: this.recipeService.loadDishTypes() },
    { key: 'dietaryTypeId', label: 'Diet type', options: this.recipeService.loadDietaryTypes() },
    { key: 'mealTypeId', label: 'Meal type', options: this.recipeService.loadMealTypes() },
  ] as const;
  protected readonly preparationTypes = PREPARATION_TYPES;
  protected readonly allergens = inject(IngredientService).loadAllergens();
  protected readonly timeRange = signal(emptyTimeRange);
  protected readonly timeError = signal('');

  protected readonly timeBounds = [
    { key: 'minPreparationTime', label: 'Minimum time' },
    { key: 'maxPreparationTime', label: 'Maximum time' },
  ] as const;

  protected readonly hasFilters = computed(() => {
    const query = this.query();
    return this.categoryFilters.some(({ key }) => query[key] !== undefined)
    || query.preparationType !== undefined
    || Boolean(query.excludedAllergenIds?.length)
    || this.timeBounds.some(({ key }) => this.timeRange()[key].value !== '');
  });

  protected readonly results = this.recipeService.loadSearch(this.query);
  protected readonly recipes = computed(() =>
    this.results.hasValue()
      ? this.results.value().content.map((dto) => this.recipeService.toRecipeCard(dto))
      : [],
  );

  constructor() {
    this.searchNameChanges.pipe(
      debounce((name) => name ? timer(250) : of(0)),
      takeUntilDestroyed(),
    ).subscribe((name) => {
      if (name !== this.query().name) {
        this.updateCriteria({ name });
      }
    });
  }

  protected updateSearchName(value: string): void {
    this.searchNameChanges.next(value.trim());
  }

  protected selectCategory(key: (typeof this.categoryFilters)[number]['key'], value: string): void {
    this.updateCriteria({ [key]: value === '' ? undefined : Number(value) });
  }

  protected selectPreparationType(value: string): void {
    this.updateCriteria({ preparationType: this.preparationTypes.find((type) => type === value) });
  }

  protected updateTimeBound(bound: TimeBound, value: string, unit: string): void {
    const input: TimeInput = { value, unit: unit === 'hours' ? 'hours' : 'minutes' };
    this.timeRange.update((range) => ({ ...range, [bound]: input }));

    const range = this.timeRange();
    const min = this.toMinutes(range.minPreparationTime);
    const max = this.toMinutes(range.maxPreparationTime);

    if ([min, max].some((time) =>
      time !== undefined && (!Number.isInteger(time) || time > 2_147_483_647)
    )) {
      this.timeError.set('Enter a non-negative whole number within the supported range.');
      return;
    }

    if (min !== undefined && max !== undefined && min > max) {
      this.timeError.set('Minimum time must be less than or equal to maximum time.');
      return;
    }

    this.timeError.set('');
    if (min !== this.query().minPreparationTime || max !== this.query().maxPreparationTime) {
      this.updateCriteria({ minPreparationTime: min, maxPreparationTime: max });
    }
  }

  protected toggleAllergen(id: number): void {
    const selected = this.query().excludedAllergenIds ?? [];
    this.updateCriteria({
      excludedAllergenIds: selected.includes(id)
        ? selected.filter((selectedId) => selectedId !== id)
        : [...selected, id],
    });
  }

  protected clearFilters(): void {
    this.timeRange.set(emptyTimeRange);
    this.timeError.set('');
    this.query.set({ name: this.query().name, page: 0 });
  }

  private toMinutes(input: TimeInput): number | undefined {
    const value = input.value.trim();
    if (value === '') {
      return undefined;
    }

    return /^\d+$/.test(value)
      ? Number(value) * (input.unit === 'hours' ? 60 : 1)
      : NaN;
  }

  protected goToPage(page: number): void {
    this.query.update((query) => ({ ...query, page }));
  }

  private updateCriteria(criteria: Partial<Omit<RecipeSearchQuery, 'page'>>): void {
    this.query.update((query) => ({ ...query, ...criteria, page: 0 }));
  }
}
