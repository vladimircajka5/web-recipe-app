import type { IngredientKind } from '../ingredients/ingredient.model';

export type RecipeFeed = 'popular' | 'newest' | 'can-prepare';

export const PREPARATION_TYPES = [
  'BOILING',
  'BAKING',
  'FRYING',
  'STEWING',
  'GRILLING',
  'BREADING',
  'STEAMING',
  'NO_HEAT',
  'OTHER',
] as const;

export type PreparationType = typeof PREPARATION_TYPES[number];

export type RecipeMapMode = 'AUTHOR_REGION' | 'RECIPE_ORIGIN';

export type MapLocationType = 'COUNTRY' | 'REGION';

export interface RecipeMapFilters{
  dishTypeId?: number;
  mealTypeId?: number;
  country?: string;
  region?: string;
  minPreparationTime?: number;
  maxPreparationTime?: number;
  minRating?: number;
}

export interface RecipeFeedQuery {
  feed: RecipeFeed;
  page: number;
  size: number;
  ingredientIds: readonly number[];
  maxMissingIngredients: number;
}

export interface RecipeSearchFilters {
  dishTypeId?: number;
  dietaryTypeId?: number;
  mealTypeId?: number;
  preparationType?: PreparationType;
  minPreparationTime?: number;
  maxPreparationTime?: number;
  excludedAllergenIds?: readonly number[];
}

export interface RecipeSearchQuery extends RecipeSearchFilters {
  name: string;
  page: number;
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
  missingIngredientCount?: number;
  missingIngredientNames?: readonly string[];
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

export interface RecipeStepDto {
  title: string | null;
  description: string | null;
  preparationType: PreparationType;
  duration: number | null;
  position: number;
  photoUrls: readonly string[];
}

export interface RecipeDetailDto extends RecipeCardDto {
  originalRecipeId: number | null;
  originalRecipeName: string | null;
  modificationDescription: string | null;
  description: string;
  origin: string | null;
  originCountry: string | null;
  originRegion: string | null;
  originCity: string | null;
  originLatitude: number | null;
  originLongitude: number | null;
  originStory: string | null;
  ratingCount: number;
  additionalPhotoUrls: readonly string[];
  videoUrl: string | null;
  uploadedVideoUrl: string | null;
  ingredients: readonly RecipeIngredientDto[];
  steps: readonly RecipeStepDto[];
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
  missingIngredientCount?: number;
  missingIngredientNames?: readonly string[];
}

export interface RecipeDetailData extends RecipeCardData {
  originalRecipeId: number | null;
  originalRecipeName: string | null;
  modificationDescription: string | null;
  additionalPhotoUrls: readonly string[];
  videoUrl: string | null;
  uploadedVideoUrl: string | null;
  description: string;
  origin: string | null;
  originLatitude: number | null;
  originLongitude: number | null;
  originStory: string | null;
  ingredients: readonly RecipeIngredientDto[];
  steps: readonly RecipeStepDto[];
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

export interface CreateRecipeStepData {
  title: string | null;
  description: string | null;
  preparationType: PreparationType;
  duration: number | null;
  photoCount: number;
  retainedPhotoUrls: string[];
}

export interface CreateRecipeData {
  originalRecipeId: number | null;
  modificationDescription: string | null;
  name: string;
  description: string;
  mealTypeId: number;
  dishTypeId: number;
  dietaryTypeId: number;
  servings: number;
  preparationTime: number;
  origin: string | null;
  originCountry?: string | null;
  originRegion?: string | null;
  originCity?: string | null;
  originLatitude?: number | null;
  originLongitude?: number | null;
  originStory: string | null;
  ingredients: CreateRecipeIngredientData[];
  steps: CreateRecipeStepData[];
  videoUrl?: string | null;
  retainedPhotoUrls: string[];
  retainedVideoUrl: string | null;
}

export interface MyRecipeRatingDto {
  value: number | null;
}

export interface RecipeMediaFiles {
  mainPhoto: File | null;
  additionalPhotos: File[];
  video: File | null;
}

export interface RecipeMapLocationDto {
  recipeId: number;
  latitude: number;
  longitude: number;
  photoUrl: string | null;
  name: string;
  author: string;
  dishType: string;
  origin: string | null;
  originCountry: string | null;
  originRegion: string | null;
  originCity: string | null;
  averageRating: number | null;
}

export interface MapLocation {
  name: string;
  country: string;
  type: MapLocationType;
  latitude: number;
  longitude: number;
  zoom: number;
  extent?: [number, number, number, number];
}

export interface RecipeOriginCoordinates {
  latitude: number;
  longitude: number;
}

export interface PhotonResponse {
  features: PhotonFeature[];
}

export interface PhotonFeature {
  properties: {
    name?: string;
    country?: string;
    countrycode?: string;
    type?: string;
    osm_value?: string;
    extent?: [number, number, number, number];
  };

  geometry: {
    type: string;
    coordinates: [number, number];
  };
}
