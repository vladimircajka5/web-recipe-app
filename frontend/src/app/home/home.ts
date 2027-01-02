import { DatePipe, formatDate } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { PantryService } from '../pantry/pantry.service';
import type { RecipeFeed, RecipeFeedQuery } from '../recipes/recipe.model';
import { RecipeService } from '../recipes/recipe.service';
import { RecipeCard } from '../shared/recipe-card/recipe-card';
import { IngredientService } from '../ingredients/ingredient.service';
import { Paginator } from '../shared/paginator/paginator';
import { SearchField } from '../shared/search-field/search-field';
import { SegmentedControl } from '../shared/segmented-control/segmented-control';

@Component({
  selector: 'app-home',
  imports: [DatePipe, RecipeCard, Paginator, SearchField, RouterLink, SegmentedControl],
  styleUrls: ['../shared/checkbox-options.css', './home.css'],
  templateUrl: './home.html',
})
export class Home {
  private readonly recipeService = inject(RecipeService);
  private readonly ingredientService = inject(IngredientService);
  private readonly pantryService = inject(PantryService);
  private readonly currentUser = inject(AuthService).currentUser;
  private readonly openPantryPreview =
    inject(ActivatedRoute).snapshot.queryParamMap.get('ingredientSource') === 'pantry';
  private readonly pantryToday = signal(formatDate(new Date(), 'yyyy-MM-dd', 'en-US'));
  private readonly pantrySearch = signal<{
    userId: number;
    ingredientIds: readonly number[];
    maxMissingIngredients: number;
  } | null>(null);

  private readonly query = signal<RecipeFeedQuery>({
    feed: this.openPantryPreview ? 'can-prepare' : 'popular',
    page: 0,
    size: 6,
    ingredientIds: [],
    maxMissingIngredients: 0,
  });

  protected readonly pageSizes = [6, 12, 21];
  protected readonly feedOptions = [
    { value: 'popular', label: 'Popular' },
    { value: 'newest', label: 'Newest' },
    { value: 'can-prepare', label: 'I Can Prepare' },
  ] as const;
  protected readonly feed = computed(() => this.query().feed);
  protected readonly pageSize = computed(() => this.query().size);
  protected readonly selectedIngredientIds = computed(() => this.query().ingredientIds);
  protected readonly maxMissingIngredients = computed(() => this.query().maxMissingIngredients);
  protected readonly usePantry = signal(this.openPantryPreview);
  protected readonly signedIn = computed(() => this.currentUser() !== null);
  protected readonly showPantry = computed(() =>
    this.feed() === 'can-prepare' && this.signedIn() && this.usePantry(),
  );
  protected readonly pantryRequest = this.pantryService.loadInventory(this.showPantry);
  protected readonly ingredientsRequest = this.ingredientService.loadIngredients(
    computed(() => this.feed() === 'can-prepare' && !this.showPantry()),
  );
  protected readonly ingredientSearch = signal('');

  protected readonly pantryItems = computed(() => {
    if (!this.pantryRequest.hasValue()) {
      return [];
    }

    const today = this.pantryToday();
    return this.pantryRequest.value().map((item) => ({
      ...item,
      expired: item.expirationDate !== null && item.expirationDate < today,
    }));
  });

  private readonly pantryIngredientIds = computed(() =>
    [...new Set(this.pantryItems().filter((item) => !item.expired).map((item) => item.ingredientId))],
  );

  protected readonly hasPantryIngredients = computed(() => this.pantryIngredientIds().length > 0);
  protected readonly pantryMissingLimit = computed(() => this.pantrySearch()?.maxMissingIngredients ?? 0);

  protected readonly filteredIngredients = computed(() => {
    const ingredients = this.ingredientsRequest.hasValue()
      ? this.ingredientsRequest.value()
      : [];
    const search = this.ingredientSearch().trim().toLowerCase();

    return ingredients.filter((ingredient) =>
      ingredient.name.toLowerCase().includes(search),
    );
  });
  
  protected readonly recipesRequest = this.recipeService.loadFeed(computed(() => {
    const query = this.query();
    if (!this.showPantry()) {
      return query;
    }

    const search = this.pantrySearch();
    if (search && search.userId === this.currentUser()?.id) {
      return {
        ...query,
        ingredientIds: search.ingredientIds,
        maxMissingIngredients: search.maxMissingIngredients,
      };
    }

    return { ...query, ingredientIds: [] };
  }));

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
      this.pantrySearch.set(null);
      this.query.update((query) => ({ ...query, feed, page: 0 }));
    }
  }

  protected selectIngredientSource(usePantry: boolean): void {
    if (this.usePantry() === usePantry) {
      return;
    }

    this.usePantry.set(usePantry);
    this.pantrySearch.set(null);
    this.query.update((query) => ({ ...query, page: 0 }));
  }

  protected searchPantry(event: Event, input: HTMLInputElement): void {
    event.preventDefault();
    const user = this.currentUser();
    if (!user || !this.showPantry() || !input.reportValidity()) {
      return;
    }

    this.pantryToday.set(formatDate(new Date(), 'yyyy-MM-dd', 'en-US'));
    const ingredientIds = this.pantryIngredientIds();
    if (ingredientIds.length === 0) {
      return;
    }

    this.pantrySearch.set({
      userId: user.id,
      ingredientIds,
      maxMissingIngredients: input.value === '' ? 0 : input.valueAsNumber,
    });
    this.query.update((query) => ({ ...query, page: 0 }));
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
