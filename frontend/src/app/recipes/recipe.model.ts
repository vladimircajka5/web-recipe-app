import type { IngredientKind } from '../ingredients/ingredient.model';

export type RecipeFeed = 'popular' | 'newest' | 'can-prepare';

export interface RecipeFeedQuery {
  feed: RecipeFeed;
  page: number;
  size: number;
  ingredientIds: readonly number[];
}

export interface RecipeCardDto {
  id: number;
  name: string;
  authorId: number;
  authorUsername: string;
  authorRegion: string | null;
  mealTypeId: number;
  mealTypeName: string;
  dishTypeId: number;
  dishTypeName: string;
  dietaryTypeId: number;
  dietaryTypeName: string;
  servings: number;
  preparationTime: number;
  mainPhotoUrl: string | null;
  creationDate: string;
  averageRating: number | null;
  allergens: readonly string[];
}

export interface RecipeIngredientDto {
  ingredientId: number;
  ingredientName: string;
  kind: IngredientKind;
  quantity: number | null;
  unitId: number | null;
  unitName: string | null;
  unitAbbreviation: string | null;
  position: number;
}

export interface RecipeDetailDto extends RecipeCardDto {
  description: string;
  origin: string | null;
  originStory: string | null;
  ratingCount: number;
  additionalPhotoUrls: readonly string[];
  videoUrl: string | null;
  uploadedVideoUrl: string | null;
  ingredients: readonly RecipeIngredientDto[];
}

export interface RecipeCardData {
  id: number;
  name: string;
  authorName: string;
  authorRegion: string | null;
  mealType: string;
  dishType: string;
  dietaryType: string;
  allergens: readonly string[] | null;
  servings: number;
  preparationTimeMinutes: number;
  mainPhotoUrl: string | null;
  averageRating: number | null;
  creationDate: string;
}

export interface RecipeDetailData extends RecipeCardData {
  additionalPhotoUrls: readonly string[];
  videoUrl: string | null;
  uploadedVideoUrl: string | null;
  description: string;
  origin: string | null;
  originStory: string | null;
  ingredients: readonly RecipeIngredientDto[];
  steps: readonly string[];
  ratingCount: number;
}

export interface RecipeTypeOption {
  id: number;
  name: string;
}

export interface CreateRecipeIngredientData {
  ingredientId: number;
  quantity: number | null;
  unitId: number | null;
}

export interface CreateRecipeData {
  name: string;
  description: string;
  mealTypeId: number;
  dishTypeId: number;
  dietaryTypeId: number;
  servings: number;
  preparationTime: number;
  origin: string | null;
  originStory: string | null;
  ingredients: CreateRecipeIngredientData[];
  videoUrl?: string | null;
}

export interface MyRecipeRatingDto {
  value: number | null;
}

export interface RecipeMediaFiles {
  mainPhoto: File | null;
  additionalPhotos: File[];
  video: File | null;
}