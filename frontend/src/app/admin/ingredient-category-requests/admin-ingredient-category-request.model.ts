import type {
  IngredientCategoryRequestStatus,
} from '../../ingredient-category-requests/ingredient-category-request-model';

export interface AdminIngredientCategoryRequestQuery {
  search: string;
  status: IngredientCategoryRequestStatus | '';
  page: number;
  size: number;
  sortBy:
    | 'id'
    | 'suggestedCategoryName'
    | 'requester.username'
    | 'createdAt'
    | 'status';
  sortDirection: 'asc' | 'desc';
}