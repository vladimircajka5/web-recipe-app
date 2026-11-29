export type ClassificationGroup =
| 'meal-types'
| 'dish-types'
| 'dietary-types'
| 'ingredient-categories'
| 'allergens';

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