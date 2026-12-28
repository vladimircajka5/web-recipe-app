import { HttpClient, httpResource, type HttpResourceRef } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import { environment } from '../../env/environment';
import { map, Observable } from 'rxjs';

import type {
  RecipeCardData,
  RecipeCardDto,
  RecipeDetailData,
  RecipeDetailDto,
  RecipeFeedQuery,
  CreateRecipeData,
  RecipeTypeOption,
  RecipeMediaFiles,
  RecipeMapLocationDto,
  RecipeMapMode,
  RecipeMapFilters,
  MapLocation,
  PhotonResponse,
  RecipeSearchQuery,
} from './recipe.model';

import type { PageResponse } from '../shared/page-response';

@Injectable({ providedIn: 'root' })
export class RecipeService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = `${environment.apiHost}/api/recipes`;

  private readonly photonUrl = 'https://photon.komoot.io/api/';

  // ===== Recipe retrieval =====

  loadFeed(query: Signal<RecipeFeedQuery>) {

    return httpResource<PageResponse<RecipeCardDto>>(() => {

      const { feed, page, size, ingredientIds, maxMissingIngredients } = query();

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
        params['maxMissingIngredients'] = maxMissingIngredients;
      }

      return {
        url: this.apiUrl,
        params,
      };
    });
  }

  loadSearch(query: Signal<RecipeSearchQuery>) {
    return httpResource<PageResponse<RecipeCardDto>>(() => {
      const { name, page, excludedAllergenIds, ...filters } = query();
      const params: Record<string, string | number> = {};

      if (name.trim()) {
        params['name'] = name.trim();
      }

      for (const [key, value] of Object.entries(filters)) {
        if (value !== undefined) {
          params[key] = value;
        }
      }

      if (excludedAllergenIds?.length) {
        params['excludedAllergenIds'] = excludedAllergenIds.join(',');
      }

      if (Object.keys(params).length === 0) {
        return undefined;
      }

      return {
        url: this.apiUrl,
        params: { ...params, page, size: 6 },
      };
    });
  }

  getRecipe(id: string): Observable<RecipeDetailDto> {

    return this.http.get<RecipeDetailDto>(`${this.apiUrl}/${id}`);
  }


  loadModifications(recipeId: Signal<string | undefined>): HttpResourceRef<RecipeCardDto[] | undefined> {
    return httpResource<RecipeCardDto[]>(() => {
      const id = recipeId();

      return id ? `${this.apiUrl}/${id}/modifications` : undefined;
    });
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
      missingIngredientCount: dto.missingIngredientCount,
      missingIngredientNames: dto.missingIngredientNames,
    };
  }

  toRecipeDetail(dto: RecipeDetailDto): RecipeDetailData {

    return {
      ...this.toRecipeCard(dto),
      originalRecipeId: dto.originalRecipeId,
      originalRecipeName: dto.originalRecipeName,
      modificationDescription: dto.modificationDescription,
      additionalPhotoUrls: dto.additionalPhotoUrls,
      videoUrl: dto.videoUrl,
      uploadedVideoUrl: dto.uploadedVideoUrl,
      description: dto.description,
      origin: dto.origin,
      originLatitude: dto.originLatitude,
      originLongitude: dto.originLongitude,
      originStory: dto.originStory,
      ingredients: dto.ingredients,
      steps: dto.steps,
      ratingCount: dto.ratingCount,
    };
  }


  // ===== Recipe types =====

  loadMealTypes(): HttpResourceRef<RecipeTypeOption[] | undefined> {

    return httpResource<RecipeTypeOption[]>(() => `${environment.apiHost}/api/meal-types`);
  }

  loadDishTypes(): HttpResourceRef<RecipeTypeOption[] | undefined> {

    return httpResource<RecipeTypeOption[]>(() => `${environment.apiHost}/api/dish-types`);
  }

  loadDietaryTypes(): HttpResourceRef<RecipeTypeOption[] | undefined> {

    return httpResource<RecipeTypeOption[]>(() => `${environment.apiHost}/api/dietary-types`);
  }


  // ===== Rating =====

  rateRecipe(recipeId: string, value: number): Observable<void> {

    return this.http.put<void>(
      `${this.apiUrl}/${recipeId}/rating`,
      { value },
    );
  }


  // ===== Create, update and delete =====

  createRecipe(data: CreateRecipeData, files?: RecipeMediaFiles, stepPhotos: File[] = []): Observable<RecipeDetailDto> {
    return this.http.post<RecipeDetailDto>(this.apiUrl, this.buildFormData(data, files, stepPhotos));
  }

  updateRecipe(id: string, data: CreateRecipeData, files: RecipeMediaFiles, stepPhotos: File[]): Observable<RecipeDetailDto> {
    return this.http.put<RecipeDetailDto>(`${this.apiUrl}/${id}`, this.buildFormData(data, files, stepPhotos));
  }

  deleteRecipe(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }


  // ===== Multipart request =====

  private buildFormData(data: CreateRecipeData, files: RecipeMediaFiles | undefined, stepPhotos: File[]): FormData {
    const body = new FormData();

    body.append('recipe', new Blob([JSON.stringify(data)], { type: 'application/json' }));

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

  // ===== Recipe map =====

  loadMapLocations(mode: Signal<RecipeMapMode>, filters: Signal<RecipeMapFilters>) {
    return httpResource<RecipeMapLocationDto[]>(() => {
      const params: Record<string, string | number> = {
        mode: mode(),
      };

      for (const [key, value] of Object.entries(filters())) {
        if (value !== undefined && value !== null && value !== '') {
          params[key] = value;
        }
      }

      return {
        url: `${this.apiUrl}/map`,
        params,
      };
    });
  }

  searchMapLocations(query: string): Observable<MapLocation[]> {
    return this.http.get<PhotonResponse>(this.photonUrl, {
      params: {
        q: query.trim(),
        lang: 'en',
        limit: 8,
        layer: ['country', 'state'],
      },
    }).pipe(
      map((response) => {
        const locations: MapLocation[] = [];

        for (const feature of response.features) {
          const properties = feature.properties;
          const [longitude, latitude] = feature.geometry.coordinates;

          if (!properties.name) {
            continue;
          }

          if (
            !Number.isFinite(latitude) ||
            !Number.isFinite(longitude) ||
            Math.abs(latitude) > 90 ||
            Math.abs(longitude) > 180
          ) {
            continue;
          }

          const isCountry =
            properties.type === 'country' ||
            properties.osm_value === 'country';

          locations.push({
            name: properties.name,
            country: properties.country ?? properties.name,
            type: isCountry ? 'COUNTRY' : 'REGION',
            latitude,
            longitude,
            zoom: isCountry ? 6 : 8,
            extent: properties.extent,
          });
        }

        return locations;
      }),
    );
  }
}
