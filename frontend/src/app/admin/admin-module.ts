import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { adminGuard } from '../auth/admin.guard';
import { ClassificationManagement } from './classification-management/classification-management';
import { IngredientAllergens } from './ingredient-allergens/ingredient-allergens';
import { AdminCategoryRequests } from './ingredient-category-requests/admin-category-requests';
import { AdminContentReports } from './content-reports/admin-content-reports';

const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'classifications' },
  { path: 'classifications', component: ClassificationManagement },
  { path: 'ingredient-allergens', component: IngredientAllergens },
  { path: 'category-requests', component: AdminCategoryRequests, canActivate: [adminGuard], },
  { path: 'reports', component: AdminContentReports, canActivate: [adminGuard] },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class AdminModule {}