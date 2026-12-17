import { HttpErrorResponse, httpResource } from '@angular/common/http';
import { DecimalPipe } from '@angular/common';

import {
  Component,
  DestroyRef,
  computed,
  inject,
  input,
  linkedSignal,
  signal,
} from '@angular/core';

import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { RouterLink } from '@angular/router';

import { environment } from '../../../env/environment';

import type {
  MyRecipeRatingDto,
  RecipeDetailDto,
} from '../recipe.model';

import { RecipeService } from '../recipe.service';
import { AuthService } from '../../auth/auth.service';
import { RecipeMediaGallery } from '../recipe-media-gallery/recipe-media-gallery';
import { ReportRecipe } from '../../reports/report-recipe/report-recipe';
import { RecipeComments } from '../../comments/recipe-comments/recipe-comments';

@Component({
  selector: 'app-recipe-detail',
  imports: [
    DecimalPipe,
    RouterLink,
    ReportRecipe,
    RecipeComments,
    RecipeMediaGallery,
  ],
  templateUrl: './recipe-detail.html',
  styleUrl: './recipe-detail.css',
})
export class RecipeDetail {

  private readonly recipeService = inject(RecipeService);

  protected readonly currentUser = inject(AuthService).currentUser;

  readonly id = input.required<string>();

  private readonly destroyRef = inject(DestroyRef);

  protected readonly ratingStars = [1, 2, 3, 4, 5] as const;

  protected readonly savingRating = signal(false);

  protected readonly ratingSaveFailed = linkedSignal({

    source: () => ({
      recipeId: this.id(),
      userId: this.currentUser()?.id,
    }),

    computation: () => false,
  });

  private readonly validId = computed(
    () => /^[1-9]\d*$/.test(this.id())
  );

  protected readonly recipeRequest = httpResource<RecipeDetailDto>(() =>

    this.validId()
      ? environment.apiHost + '/api/recipes/' + this.id()
      : undefined,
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

    return !this.validId() ||
      (error instanceof HttpErrorResponse && error.status === 404);
  });

  protected readonly recipe = computed(() =>

    this.recipeRequest.hasValue()
      ? this.recipeService.toRecipeDetail(this.recipeRequest.value())
      : undefined,
  );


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