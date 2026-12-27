import { HttpErrorResponse, httpResource } from '@angular/common/http';
import { DecimalPipe } from '@angular/common';
import { Component, DestroyRef, computed, inject, input, linkedSignal, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { Router, RouterLink } from '@angular/router';

import { environment } from '../../../env/environment';

import type { MyRecipeRatingDto, RecipeCardData, RecipeDetailDto } from '../recipe.model';

import { RecipeService } from '../recipe.service';
import { FavoriteRecipeService } from '../favorite-recipe.service';
import { FavoriteButton } from '../../shared/favorite-button/favorite-button';
import { RecipeCard } from '../../shared/recipe-card/recipe-card';
import { AuthService } from '../../auth/auth.service';
import { RecipeMediaGallery } from '../recipe-media-gallery/recipe-media-gallery';
import { ReportRecipe } from '../../reports/report-recipe/report-recipe';
import { RecipeComments } from '../../comments/recipe-comments/recipe-comments';
import { getHttpErrorMessage } from '../../shared/http-error-message';

@Component({
  selector: 'app-recipe-detail',
  imports: [DecimalPipe, RouterLink, ReportRecipe, RecipeComments, RecipeMediaGallery, FavoriteButton, RecipeCard],
  templateUrl: './recipe-detail.html',
  styleUrls: ['../../shared/disclosure.css', './recipe-detail.css'],
})
export class RecipeDetail {

  private readonly recipeService = inject(RecipeService);
  private readonly favoriteService = inject(FavoriteRecipeService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly currentUser = inject(AuthService).currentUser;

  readonly id = input.required<string>();
  readonly from = input<string>();

  protected readonly ratingStars = [1, 2, 3, 4, 5] as const;

  protected readonly savingRating = signal(false);

  protected readonly ratingSaveFailed = linkedSignal({

    source: () => ({
      recipeId: this.id(),
      userId: this.currentUser()?.id,
    }),

    computation: () => false,
  });

  protected readonly deleting = signal<boolean>(false);
  protected readonly deleteError = signal<string | null>(null);

  private readonly validId = computed(() => /^[1-9]\d*$/.test(this.id()));

  protected readonly recipeRequest = httpResource<RecipeDetailDto>(() =>
    this.validId() ? environment.apiHost + '/api/recipes/' + this.id() : undefined,
  );

  protected readonly myRatingRequest = httpResource<MyRecipeRatingDto>(() => {

    if (!this.validId() || !this.currentUser()) {
      return undefined;
    }

    return {
      url: `${environment.apiHost}/api/recipes/${this.id()}/rating`,
    };
  });

  protected readonly notFound = computed(() => {

    const error = this.recipeRequest.error();

    return !this.validId() || (error instanceof HttpErrorResponse && error.status === 404);
  });

  protected readonly recipe = computed(() =>
    this.recipeRequest.hasValue()
      ? this.recipeService.toRecipeDetail(this.recipeRequest.value())
      : undefined,
  );

  protected readonly isOwner = computed(() => {

    const user = this.currentUser();

    return !!user && this.recipeRequest.hasValue() && this.recipeRequest.value().authorId === user.id;
  });


  // ===== Recipe navigation =====

  protected readonly returnToFavorites = computed<boolean>(() => this.from() === 'favorites');

  protected readonly backToMyRecipes = computed<boolean>(() => this.from() === 'my-recipes' || this.returnToFavorites());


  // ===== Recipe modifications =====

  protected readonly modificationsRequest = this.recipeService.loadModifications(
    computed<string | undefined>(() => this.validId() ? this.id() : undefined),
  );

  protected readonly modifications = computed<RecipeCardData[]>(() => {
    const recipes: RecipeCardData[] = [];

    if (this.modificationsRequest.hasValue()) {
      for (const dto of this.modificationsRequest.value()) {
        recipes.push(this.recipeService.toRecipeCard(dto));
      }
    }

    return recipes;
  });


  // ===== Recipe scaling =====

  protected readonly selectedServings = linkedSignal<{ id: string; servings: number }, number>({

    source: () => ({
      id: this.id(),
      servings: this.recipe()?.servings ?? 1,
    }),

    computation: (source, previous) => {

      if (previous && previous.source.id === source.id && previous.source.servings === source.servings) {
        return previous.value;
      }

      return source.servings;
    },
  });


  // ===== Delete recipe =====

  protected openDeleteDialog(dialog: HTMLDialogElement): void {
    if (!this.isOwner()) {
      return;
    }

    this.deleteError.set(null);
    dialog.showModal();
  }

  protected deleteRecipe(dialog: HTMLDialogElement): void {
    const user = this.currentUser();

    if (!user || !this.isOwner() || this.deleting()) {
      return;
    }

    this.deleting.set(true);
    this.deleteError.set(null);

    this.recipeService.deleteRecipe(this.id()).pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.deleting.set(false)))
      .subscribe({
        next: () => {
          dialog.close();

          this.favoriteService.favoritesRequest.reload();

          this.router.navigate(['/users', user.id, 'recipes'], {
            queryParams: { tab: this.returnToFavorites() ? 'favorites' : null },
          });
        },

        error: (error: HttpErrorResponse) => {
          this.deleteError.set(getHttpErrorMessage(error, 'Could not delete recipe.'));
        },
      });
  }


  // ===== Rating =====

  protected saveRating(value: number): void {

    const user = this.currentUser();

    if (
      !user ||
      this.savingRating() ||
      !this.myRatingRequest.hasValue() ||
      this.myRatingRequest.value().value === value
    ) {
      return;
    }

    const recipeId = this.id();

    const isCurrentRecipe = () =>
      this.id() === recipeId &&
      this.currentUser()?.id === user.id;

    this.ratingSaveFailed.set(false);
    this.savingRating.set(true);

    this.recipeService.rateRecipe(recipeId, value)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.savingRating.set(false)),
      )
      .subscribe({

        next: () => {

          if (isCurrentRecipe()) {

            this.myRatingRequest.set({ value });
            this.recipeRequest.reload();
          }
        },

        error: () => {

          if (isCurrentRecipe()) {
            this.ratingSaveFailed.set(true);
          }
        },
      });
  }
}
