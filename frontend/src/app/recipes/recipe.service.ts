import { httpResource } from '@angular/common/http';
import { Injectable, type Signal } from '@angular/core';
import { environment } from '../../env/environment';
import type {
  RecipeCardData,
  RecipeCardDto,
  RecipeDetailData,
  RecipeDetailDto,
  RecipeFeed,
} from './recipe.model';

@Injectable({ providedIn: 'root' })
export class RecipeService {
  loadFeed(feed: Signal<RecipeFeed>) {
    return httpResource<RecipeCardDto[]>(() => ({
      url: environment.apiHost + '/api/recipes',
      params: { sort: feed() },
    }));
  }

  toRecipeCard(dto: RecipeCardDto): RecipeCardData {
    return {
      id: dto.id,
      name: dto.name,
      authorName: dto.authorUsername,
      mealType: dto.mealTypeName,
      dishType: dto.dishTypeName,
      dietaryType: dto.dietaryTypeName,
      servings: dto.servings,
      preparationTimeMinutes: dto.preparationTime,
      mainPhotoUrl: dto.mainPhotoUrl,
      averageRating: dto.averageRating,
      creationDate: dto.creationDate,
      allergens: null,
    };
  }

  toRecipeDetail(dto: RecipeDetailDto): RecipeDetailData {
    return {
      ...this.toRecipeCard(dto),
      description: dto.description,
      ingredients: [],
      steps: [],
    };
  }
}