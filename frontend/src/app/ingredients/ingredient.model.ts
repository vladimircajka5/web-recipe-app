export type IngredientKind = 'GENERIC' | 'BRANDED';

export interface IngredientOption {
  id: number;
  name: string;
  kind: IngredientKind;
  defaultUnitId: number;
}

export interface MeasurementUnitOption {
  id: number;
  name: string;
  abbreviation: string;
}

export interface AllergenOption {
  id: number;
  name: string;
}

export interface UpdateIngredientAllergensData {
  allergenIds: number[];
}