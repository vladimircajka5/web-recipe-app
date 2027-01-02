export interface ShoppingListDto {
  id: number;
  name: string;
  createdAt: string;
  plannedShoppingAt: string | null;
  plannedShoppingZone: string | null;
}

export interface SaveShoppingListData {
  name: string;
  plannedShoppingAt: string | null;
  plannedShoppingZone: string | null;
}