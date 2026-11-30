export interface IngredientOption {
  id: number;
  name: string;
}

export interface AllergenOption {
  id: number;
  name: string;
}

export interface UpdateIngredientAllergensData {
  allergenIds: number[];
}