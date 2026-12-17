import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import { environment } from '../../env/environment';
import { Observable } from 'rxjs';

import type {
  RecipeCardData,
  RecipeCardDto,
  RecipeDetailData,
  RecipeDetailDto,
  RecipeFeedQuery,
  CreateRecipeData,
  RecipeTypeOption,
  RecipeMediaFiles,
} from './recipe.model';

import type { PageResponse } from '../shared/page-response';

@Injectable({ providedIn: 'root' })
export class RecipeService {

  private readonly http = inject(HttpClient);


  // ===== Recipe retrieval =====

  loadFeed(query: Signal<RecipeFeedQuery>) {

    return httpResource<PageResponse<RecipeCardDto>>(() => {

      const { feed, page, size, ingredientIds } = query();

      const params: Record<string, string | number> = {
        sort: feed,
        page,
        size,
      };

      if (feed === 'can-prepare') {

        if (ingredientIds.length === 0) {
          return undefined;
        }

        params['ingredientIds'] = ingredientIds.join(',');
      }

      return {
        url: `${environment.apiHost}/api/recipes`,
        params,
      };
    });
  }

  getRecipe(id: string): Observable<RecipeDetailDto> {

    return this.http.get<RecipeDetailDto>(
      `${environment.apiHost}/api/recipes/${id}`
    );
  }


  // ===== DTO mapping =====

  toRecipeCard(dto: RecipeCardDto): RecipeCardData {

    return {
      id: dto.id,
      name: dto.name,
      authorName: dto.authorUsername,
      authorRegion: dto.authorRegion,
      mealType: dto.mealTypeName,
      dishType: dto.dishTypeName,
      dietaryType: dto.dietaryTypeName,
      servings: dto.servings,
      preparationTimeMinutes: dto.preparationTime,
      mainPhotoUrl: dto.mainPhotoUrl,
      averageRating: dto.averageRating,
      creationDate: dto.creationDate,
      allergens: dto.allergens,
    };
  }

  toRecipeDetail(dto: RecipeDetailDto): RecipeDetailData {

    return {
      ...this.toRecipeCard(dto),
      additionalPhotoUrls: dto.additionalPhotoUrls,
      videoUrl: dto.videoUrl,
      uploadedVideoUrl: dto.uploadedVideoUrl,
      description: dto.description,
      origin: dto.origin,
      originStory: dto.originStory,
      ingredients: dto.ingredients,
      steps: dto.steps,
      ratingCount: dto.ratingCount,
    };
  }


  // ===== Recipe types =====

  loadMealTypes() {

    return httpResource<RecipeTypeOption[]>(
      () => `${environment.apiHost}/api/meal-types`
    );
  }

  loadDishTypes() {

    return httpResource<RecipeTypeOption[]>(
      () => `${environment.apiHost}/api/dish-types`
    );
  }

  loadDietaryTypes() {

    return httpResource<RecipeTypeOption[]>(
      () => `${environment.apiHost}/api/dietary-types`
    );
  }


  // ===== Rating =====

  rateRecipe(recipeId: string, value: number): Observable<void> {

    return this.http.put<void>(
      `${environment.apiHost}/api/recipes/${recipeId}/rating`,
      { value },
    );
  }


  // ===== Create, update and delete =====

  createRecipe(
    data: CreateRecipeData,
    files?: RecipeMediaFiles,
    stepPhotos: File[] = []
  ): Observable<RecipeDetailDto> {

    if (!files && stepPhotos.length === 0) {

      return this.http.post<RecipeDetailDto>(
        `${environment.apiHost}/api/recipes`,
        data
      );
    }

    return this.http.post<RecipeDetailDto>(
      `${environment.apiHost}/api/recipes`,
      this.buildFormData(data, files, stepPhotos)
    );
  }

  updateRecipe(
    id: string,
    data: CreateRecipeData,
    files: RecipeMediaFiles,
    stepPhotos: File[]
  ): Observable<RecipeDetailDto> {

    return this.http.put<RecipeDetailDto>(
      `${environment.apiHost}/api/recipes/${id}`,
      this.buildFormData(data, files, stepPhotos)
    );
  }

  deleteRecipe(id: string): Observable<void> {

    return this.http.delete<void>(
      `${environment.apiHost}/api/recipes/${id}`
    );
  }


  // ===== Multipart request =====

  private buildFormData(
    data: CreateRecipeData,
    files: RecipeMediaFiles | undefined,
    stepPhotos: File[]
  ): FormData {

    const body = new FormData();

    body.append(
      'recipe',
      new Blob([JSON.stringify(data)], {
        type: 'application/json',
      })
    );

    if (files) {

      if (files.mainPhoto) {
        body.append('mainPhoto', files.mainPhoto);
      }

      for (const photo of files.additionalPhotos) {
        body.append('additionalPhotos', photo);
      }

      if (files.video) {
        body.append('video', files.video);
      }
    }

    for (const photo of stepPhotos) {
      body.append('stepPhotos', photo);
    }

    return body;
  }
}