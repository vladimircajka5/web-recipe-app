import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { ClassificationManagement } from './classification-management';
import { IngredientAllergens } from '../ingredient-allergens/ingredient-allergens';

import { adminGuard } from '../../auth/admin.guard';
import { AdminCategoryRequests } from '../ingredient-category-requests/admin-category-requests';

const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'classifications' },
  { path: 'classifications', component: ClassificationManagement },
  { path: 'ingredient-allergens', component: IngredientAllergens },
  { path: 'category-requests', component: AdminCategoryRequests, canActivate: [adminGuard], },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class AdminModule {}