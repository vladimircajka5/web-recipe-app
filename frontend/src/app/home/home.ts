import { Component, computed, inject, signal } from '@angular/core';
import type { RecipeFeed, RecipeFeedQuery } from '../recipes/recipe.model';
import { RecipeService } from '../recipes/recipe.service';
import { RecipeCard } from '../shared/recipe-card/recipe-card';
import { IngredientService } from '../ingredients/ingredient.service';
import { Paginator } from '../shared/paginator/paginator';
import { SearchField } from '../shared/search-field/search-field';

@Component({
  selector: 'app-home',
  imports: [RecipeCard, Paginator, SearchField],
  styleUrls: ['../shared/checkbox-options.css', './home.css'],
  templateUrl: './home.html',
})
export class Home {
  private readonly recipeService = inject(RecipeService);
  private readonly ingredientService = inject(IngredientService);

  private readonly query = signal<RecipeFeedQuery>({
    feed: 'popular',
    page: 0,
    size: 6,
    ingredientIds: [],
    maxMissingIngredients: 0,
  });

  protected readonly pageSizes = [6, 12, 21];
  protected readonly feed = computed(() => this.query().feed);
  protected readonly pageSize = computed(() => this.query().size);
  protected readonly selectedIngredientIds = computed(() => this.query().ingredientIds);
  protected readonly maxMissingIngredients = computed(() => this.query().maxMissingIngredients);
  protected readonly ingredientsRequest = this.ingredientService.loadIngredients(
    computed(() => this.feed() === 'can-prepare'),
  );
  protected readonly ingredientSearch = signal('');

  protected readonly filteredIngredients = computed(() => {
    const ingredients = this.ingredientsRequest.hasValue()
      ? this.ingredientsRequest.value()
      : [];
    const search = this.ingredientSearch().trim().toLowerCase();

    return ingredients.filter((ingredient) =>
      ingredient.name.toLowerCase().includes(search),
    );
  });
  
  protected readonly recipesRequest = this.recipeService.loadFeed(this.query);

  protected readonly resultPage = computed(() =>
    this.recipesRequest.hasValue() ? this.recipesRequest.value() : undefined,
  );

  protected readonly recipes = computed(() => {
    const result = this.resultPage();
    if (!result) {
      return [];
    }

    return result.content.map((dto) => this.recipeService.toRecipeCard(dto));
  });

  protected selectFeed(feed: RecipeFeed) {
    if (feed !== this.feed()) {
      this.query.update((query) => ({ ...query, feed, page: 0 }));
    }
  }

  protected toggleIngredient(id: number) {
    this.query.update((query) => {
      const ingredientIds = query.ingredientIds.includes(id)
        ? query.ingredientIds.filter((ingredientId) => ingredientId !== id)
        : [...query.ingredientIds, id];

      return { ...query, ingredientIds, page: 0 };
    });
  }

  protected clearIngredients(): void {
    this.query.update((query) => ({ ...query, ingredientIds: [], page: 0 }));
  }

  protected selectPageSize(value: string) {
    const size = Number(value);
    if (this.pageSizes.includes(size) && size !== this.pageSize()) {
      this.query.update((query) => ({ ...query, size, page: 0 }));
    }
  }

  protected updateMaxMissingIngredients(input: HTMLInputElement): void {
    if (!input.reportValidity()) {
      return;
    }

    const maxMissingIngredients = input.value === '' ? 0 : input.valueAsNumber;
    if (maxMissingIngredients !== this.maxMissingIngredients()) {
      this.query.update((query) => ({ ...query, maxMissingIngredients, page: 0 }));
    }
  }

  protected goToPage(page: number) {
    this.query.update((query) => ({ ...query, page }));
  }
}
