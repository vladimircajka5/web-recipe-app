import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { debounce, of, Subject, timer } from 'rxjs';
import { Paginator } from '../../shared/paginator/paginator';
import { RecipeCard } from '../../shared/recipe-card/recipe-card';
import { SearchField } from '../../shared/search-field/search-field';
import { PREPARATION_TYPES } from '../recipe.model';
import type { RecipeSearchQuery } from '../recipe.model';
import { RecipeService } from '../recipe.service';

@Component({
  selector: 'app-recipe-search',
  imports: [RecipeCard, Paginator, SearchField],
  templateUrl: './recipe-search.html',
  styleUrl: './recipe-search.css',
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
  protected readonly hasFilters = computed(() => {
    const query = this.query();
    return this.categoryFilters.some(({ key }) => query[key] !== undefined)
      || query.preparationType !== undefined;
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

  protected clearFilters(): void {
    this.query.set({ name: this.query().name, page: 0 });
  }

  protected goToPage(page: number): void {
    this.query.update((query) => ({ ...query, page }));
  }

  private updateCriteria(criteria: Partial<Omit<RecipeSearchQuery, 'page'>>): void {
    this.query.update((query) => ({ ...query, ...criteria, page: 0 }));
  }
}
