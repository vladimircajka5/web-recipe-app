import { Component, computed, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';

import { AuthService } from '../../auth/auth.service';
import { FavoriteRecipeService } from '../../recipes/favorite-recipe.service';

// Displays a button for adding or removing a favorite recipe.
@Component({
  selector: 'app-favorite-button',
  templateUrl: './favorite-button.html',
  styleUrl: './favorite-button.css',
})
export class FavoriteButton {

  // ===== Dependencies =====

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly favoriteService = inject(FavoriteRecipeService);


  // ===== Input and state =====

  readonly recipeId = input.required<number>();

  protected readonly favorite = computed<boolean>(() => this.favoriteService.isFavorite(this.recipeId()));
  protected readonly animated = signal<boolean>(false);
  protected readonly failed = signal<boolean>(false);


  // ===== Favorite management =====

  protected toggleFavorite(): void {
    if (!this.authService.currentUser()) {
      this.router.navigate(['/login']);
      return;
    }

    if (this.favoriteService.saving() || this.favoriteService.favoritesRequest.isLoading()) {
      return;
    }

    if (!this.favoriteService.favoritesRequest.hasValue()) {
      this.favoriteService.favoritesRequest.reload();
      return;
    }

    this.failed.set(false);
    this.animated.set(!this.favorite());

    this.favoriteService.updateFavorite(this.recipeId(), !this.favorite()).subscribe({
      error: () => {
        this.failed.set(true);
        this.animated.set(false);
      },
    });
  }


  // ===== Button tooltip =====

  protected getTitle(): string {
    if (this.failed() || this.favoriteService.favoritesRequest.error()) {
      return 'Could not update favorites. Try again.';
    }

    return this.favorite() ? 'Remove from Favorites' : 'Add to Favorites';
  }
}