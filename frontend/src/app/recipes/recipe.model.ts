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

export interface RecipeDetailDto extends RecipeCardDto {
  description: string;
  origin: string | null;
  originStory: string | null;
  ratingCount: number;
}

export interface RecipeCardData {
  id: number;
  name: string;
  authorName: string;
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
  description: string;
  origin: string | null;
  originStory: string | null;
  ingredients: readonly string[];
  steps: readonly string[];
  ratingCount: number;
}

export interface RecipeTypeOption {
  id: number;
  name: string;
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
}

export interface MyRecipeRatingDto {
  value: number | null;
}
