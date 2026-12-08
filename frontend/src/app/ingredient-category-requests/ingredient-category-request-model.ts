export type IngredientCategoryRequestStatus = 
| 'PENDING'
| 'APPROVED'
| 'REJECTED';

export interface CreateIngredientCategoryRequestData {
    elementName: string;
    suggestedCategoryName: string;
    explanation: string | null;
}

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
    }