import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { finalize, Observable, tap } from 'rxjs';

import { environment } from '../../env/environment';
import { AuthService } from '../auth/auth.service';
import type { RecipeCardDto } from './recipe.model';

// Manages the authenticated user's favorite recipes.
@Injectable({ providedIn: 'root' })
export class FavoriteRecipeService {

  // ===== Dependencies =====

  private readonly http = inject(HttpClient);
  private readonly authService = inject(AuthService);
  private readonly apiUrl = `${environment.apiHost}/api/users/me/favorites`;


  // ===== Favorite recipes =====

  private readonly userId = computed<number | null>(() => this.authService.currentUser()?.id ?? null);

  readonly favoritesRequest = httpResource<RecipeCardDto[]>(() => {
    return this.userId() === null ? undefined : { url: this.apiUrl };
  });

  readonly saving = signal<boolean>(false);


  // ===== Favorite management =====

  isFavorite(recipeId: number): boolean {
    if (this.userId() === null || !this.favoritesRequest.hasValue()) {
      return false;
    }

    return this.favoritesRequest.value().some(recipe => recipe.id === recipeId);
  }

  updateFavorite(recipeId: number, favorite: boolean): Observable<void> {
    this.saving.set(true);

    const request: Observable<void> = favorite ? this.http.put<void>(`${this.apiUrl}/${recipeId}`, null)
      : this.http.delete<void>(`${this.apiUrl}/${recipeId}`);

    return request.pipe(
      tap(() => this.favoritesRequest.reload()),
      finalize(() => this.saving.set(false))
    );
  }
}