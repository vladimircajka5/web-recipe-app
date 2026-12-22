import { Component, computed, inject, signal } from '@angular/core';
import { Paginator } from '../../shared/paginator/paginator';
import { RecipeCard } from '../../shared/recipe-card/recipe-card';
import { SearchField } from '../../shared/search-field/search-field';
import { RecipeService } from '../recipe.service';

@Component({
  selector: 'app-recipe-search',
  imports: [RecipeCard, Paginator, SearchField],
  templateUrl: './recipe-search.html',
  styleUrl: './recipe-search.css',
})
export class RecipeSearch {
  private readonly recipeService = inject(RecipeService);
  private readonly query = signal({ name: '', page: 0 });

  protected readonly searchName = signal('');
  protected readonly results = this.recipeService.loadSearch(this.query);
  protected readonly recipes = computed(() =>
    this.results.hasValue()
      ? this.results.value().content.map((dto) => this.recipeService.toRecipeCard(dto))
      : [],
  );

  protected updateSearchName(value: string): void {
    this.searchName.set(value);

    if (!value.trim() && this.query().name) {
      this.query.set({ name: '', page: 0 });
    }
  }

  protected search(event: Event): void {
    event.preventDefault();
    this.query.set({ name: this.searchName().trim(), page: 0 });
  }

  protected goToPage(page: number): void {
    this.query.update((query) => ({ ...query, page }));
  }
}
