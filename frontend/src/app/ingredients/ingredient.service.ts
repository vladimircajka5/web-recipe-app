import { httpResource } from '@angular/common/http';
import { Injectable, type Signal } from '@angular/core';
import { environment } from '../../env/environment';
import type { IngredientOption } from './ingredient.model';

@Injectable({ providedIn: 'root' })
export class IngredientService {
  loadIngredients(enabled: Signal<boolean>) {
    return httpResource<IngredientOption[]>(() => {
      if (!enabled()) {
        return undefined;
      }

      return `${environment.apiHost}/api/ingredients`;
    });
  }
}