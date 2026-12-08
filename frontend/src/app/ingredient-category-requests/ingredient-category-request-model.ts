export type IngredientCategoryRequestStatus = 'PENDING';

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
}