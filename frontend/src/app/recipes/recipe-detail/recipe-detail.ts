import { HttpErrorResponse, httpResource } from '@angular/common/http';
import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { environment } from '../../../env/environment';
import type { MyRecipeRatingDto, RecipeDetailDto } from '../recipe.model';
import { RecipeService } from '../recipe.service';
import { AuthService } from '../../auth/auth.service';
import { ReportRecipe } from '../../reports/report-recipe/report-recipe';
import { RecipeComments } from '../../comments/recipe-comments/recipe-comments';

@Component({
  selector: 'app-recipe-detail',
  imports: [RouterLink, ReportRecipe, RecipeComments],
  templateUrl: './recipe-detail.html',
  styleUrl: './recipe-detail.css',
})
export class RecipeDetail {
  private readonly recipeService = inject(RecipeService);
  protected readonly currentUser = inject(AuthService).currentUser;

  readonly id = input.required<string>();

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
}