// ===== Request statuses =====

export const CATEGORY_REQUEST_STATUSES = [
  { value: 'PENDING', label: 'Pending' },
  { value: 'APPROVED', label: 'Approved' },
  { value: 'REJECTED', label: 'Rejected' },
  { value: 'ALTERNATIVE_SUGGESTED', label: 'Alternative suggested' },
] as const;

export type IngredientCategoryRequestStatus =
  (typeof CATEGORY_REQUEST_STATUSES)[number]['value'];


// ===== Request submission =====

export interface CreateIngredientCategoryRequestData {
  elementName: string;
  suggestedCategoryName: string;
  explanation: string | null;
}


// ===== Request decisions =====

export interface SuggestAlternativeCategoryData {
  categoryId: number;
  comment: string | null;
}


// ===== Request details =====

export interface IngredientCategoryRequestDto {
  id: number;
  requesterId: number;
  requesterUsername: string;
  elementName: string;
  suggestedCategoryName: string;
  explanation: string | null;
  status: IngredientCategoryRequestStatus;
  createdAt: string;
  createdCategoryId: number | null;
  createdCategoryName: string | null;
  decidedById: number | null;
  decidedByUsername: string | null;
  decidedAt: string | null;
  alternativeCategoryId: number | null;
  alternativeCategoryName: string | null;
  alternativeComment: string | null;
}


// ===== Request pagination =====

export interface MyCategoryRequestsQuery {
  page: number;
  size: number;
}