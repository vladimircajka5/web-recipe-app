export interface ShoppingListDto {
  id: number;
  name: string;
  createdAt: string;
  plannedShoppingAt: string | null;
  plannedShoppingZone: string | null;
  permanentlyActive: boolean;
  archivedAt: string | null;
}

export interface SaveShoppingListData {
  name: string;
  plannedShoppingAt: string | null;
  plannedShoppingZone: string | null;
  permanentlyActive: boolean;
}

export interface ShoppingListItemDto {
  id: number;
  ingredientId: number;
  ingredientName: string;
  quantity: number | null;
  unitId: number | null;
  unitAbbreviation: string | null;
  purchased: boolean;
  purchasedByAutoArchive: boolean;
}

export interface UpdateShoppingListItemData {
  quantity: number;
  unitId: number;
}

export interface CreateShoppingListItemData extends UpdateShoppingListItemData {
  ingredientId: number;
}
