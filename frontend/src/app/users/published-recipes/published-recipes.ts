import { AuthService } from '../../auth/auth.service';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { RecipeService } from '../../recipes/recipe.service';
import { FavoriteRecipeService } from '../../recipes/favorite-recipe.service';
import { RecipeCard } from '../../shared/recipe-card/recipe-card';
import { UserService } from '../user.service';
import type { RecipeCardData } from '../../recipes/recipe.model';

// Displays the selected user's published recipes and private favorites.
@Component({
  selector: 'app-published-recipes',
  imports: [RecipeCard, RouterLink],
  templateUrl: './published-recipes.html',
  styleUrl: './published-recipes.css',
})
export class PublishedRecipes {

  // ===== Dependencies =====

  private readonly authService = inject(AuthService);
  protected readonly currentUser = this.authService.currentUser;
  private readonly userService = inject(UserService);
  private readonly recipeService = inject(RecipeService);
  private readonly favoriteService = inject(FavoriteRecipeService);


  // ===== Profile input and tabs =====

  readonly id = input.required<string>();
  readonly tab = input<string>();

  protected readonly profileRequest = this.userService.loadProfile(this.id);

  protected readonly isOwner = computed<boolean>(() => this.currentUser()?.id === Number(this.id()));
  protected readonly showFavorites = computed<boolean>(() => this.isOwner() && this.tab() === 'favorites');


  // ===== Recipe retrieval and mapping =====

  protected readonly recipesRequest = this.userService.loadPublishedRecipes(this.id);

  protected readonly activeRequest = computed(() => {
    return this.showFavorites() ? this.favoriteService.favoritesRequest : this.recipesRequest;
  });

  protected readonly notFound = computed<boolean>(() => {
    const error = this.activeRequest().error();
    return !this.showFavorites() && error instanceof HttpErrorResponse && error.status === 404;
  });

  protected readonly recipes = computed<RecipeCardData[]>(() => {
    const request = this.activeRequest();

    if (!request.hasValue()) {
      return [];
    }

    return (request.value() ?? []).map(dto => this.recipeService.toRecipeCard(dto));
  });


  // ===== Favorite retrieval =====

  protected reloadFavorites(): void {
    if (this.isOwner() && !this.favoriteService.saving()) {
      this.favoriteService.favoritesRequest.reload();
    }
  }
}