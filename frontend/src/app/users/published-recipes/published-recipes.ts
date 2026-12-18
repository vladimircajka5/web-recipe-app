import { AuthService } from '../../auth/auth.service';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { RecipeService } from '../../recipes/recipe.service';
import { RecipeCard } from '../../shared/recipe-card/recipe-card';
import { UserService } from '../user.service';

// Displays recipes published by the selected user.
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


  // ===== Profile input =====

  readonly id = input.required<string>();


  // ===== Recipe retrieval and mapping =====

  protected readonly recipesRequest = this.userService.loadPublishedRecipes(this.id);

  protected readonly notFound = computed(() => {
    const error = this.recipesRequest.error();
    return error instanceof HttpErrorResponse && error.status === 404;
  });

  protected readonly recipes = computed(() => {
    if (!this.recipesRequest.hasValue()) {
      return [];
    }

    return this.recipesRequest.value().map(
      (dto) => this.recipeService.toRecipeDetail(dto)
    );
  });
}
