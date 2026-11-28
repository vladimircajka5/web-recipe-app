import { Component, computed, inject, signal } from '@angular/core';
import type { RecipeFeed, RecipeFeedQuery } from '../recipes/recipe.model';
import { RecipeService } from '../recipes/recipe.service';
import { RecipeCard } from '../shared/recipe-card/recipe-card';

@Component({
  selector: 'app-home',
  imports: [RecipeCard],
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  private readonly recipeService = inject(RecipeService);

  private readonly query = signal<RecipeFeedQuery>({
    feed: 'popular',
    page: 0,
    size: 5,
  });

  protected readonly pageSizes = [5, 10, 20];
  protected readonly feed = computed(() => this.query().feed);
  protected readonly pageSize = computed(() => this.query().size);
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

  protected selectPageSize(value: string) {
    const size = Number(value);
    if (this.pageSizes.includes(size) && size !== this.pageSize()) {
      this.query.update((query) => ({ ...query, size, page: 0 }));
    }
  }

  protected goToPage(page: number) {
    this.query.update((query) => ({ ...query, page }));
  }
}