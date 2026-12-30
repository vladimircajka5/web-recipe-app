export const CLASSIFICATION_GROUPS = [
  { value: 'meal-types', label: 'Meal types' },
  { value: 'dish-types', label: 'Dish types' },
  { value: 'dietary-types', label: 'Dietary types' },
  { value: 'ingredient-categories', label: 'Ingredient categories' },
  { value: 'allergens', label: 'Allergens' },
] as const;

export type ClassificationGroup = (typeof CLASSIFICATION_GROUPS)[number]['value'];

export interface ClassificationData {
  id: number;
  name: string;
}

export interface CreateClassificationData {
  name: string;
}

export interface ClassificationQuery {
  search: string;
  page: number;
  size: number;
  sortBy: 'id' | 'name';
  sortDirection: 'asc' | 'desc';
}