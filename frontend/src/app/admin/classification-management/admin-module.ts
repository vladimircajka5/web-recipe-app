import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { ClassificationManagement } from './classification-management';
import { IngredientAllergens } from '../ingredient-allergens/ingredient-allergens';

const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'classifications' },
  { path: 'classifications', component: ClassificationManagement },
  { path: 'ingredient-allergens', component: IngredientAllergens },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class AdminModule {}