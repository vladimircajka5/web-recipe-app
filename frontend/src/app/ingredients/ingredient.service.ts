import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import { Observable } from 'rxjs'

import { environment } from '../../env/environment';
import type { AllergenOption, IngredientOption, UpdateIngredientAllergensData, MeasurementUnitOption } from './ingredient.model';

@Injectable({ providedIn: 'root' })
export class IngredientService {
  private readonly http = inject(HttpClient);

  loadIngredients(enabled: Signal<boolean>) {
    return httpResource<IngredientOption[]>(() => {
      if (!enabled()) {
        return undefined;
      }

      return `${environment.apiHost}/api/ingredients`;
    });
  }

  loadAllergens(){
    return httpResource<AllergenOption[]>(
      () => `${environment.apiHost}/api/allergens`
    );
  }

   loadIngredientAllergens(ingredientId: Signal<number | null>) {
    return httpResource<AllergenOption[]>(() => {
      const id = ingredientId();

      if (id === null) {
        return undefined;
      }

      return `${environment.apiHost}/api/ingredients/${id}/allergens`;
    });
  }

  loadMeasurementUnits() {
    return httpResource<MeasurementUnitOption[]>(
      () => `${environment.apiHost}/api/ingredients/measurement-units`
    );
  }

  updateIngredientAllergens(
    ingredientId: number,
    data: UpdateIngredientAllergensData
  ): Observable<AllergenOption[]> {
    return this.http.put<AllergenOption[]>(
      `${environment.apiHost}/api/ingredients/${ingredientId}/allergens`,
      data
    );
  }
}