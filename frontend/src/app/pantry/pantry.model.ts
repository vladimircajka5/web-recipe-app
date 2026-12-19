export interface PantryItemDto {
  id: number;
  ingredientId: number;
  ingredientName: string;
  brand: string | null;
  quantity: number | null;
  unitId: number | null;
  unitAbbreviation: string | null;
  expirationDate: string | null;
}

export interface SavePantryItemData {
  ingredientId: number;
  brand?: string | null;
  quantity?: number | null;
  unitId?: number | null;
  expirationDate?: string | null;
}