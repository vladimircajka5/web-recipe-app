import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { adminGuard } from '../auth/admin.guard';
import { ClassificationManagement } from './classification-management/classification-management';
import { IngredientAllergens } from './ingredient-allergens/ingredient-allergens';
import { AdminCategoryRequests } from './ingredient-category-requests/admin-category-requests';
import { AdminContentReports } from './content-reports/admin-content-reports';
import { NotificationList } from '../notifications/notification-list/notification-list';

const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'classifications' },
  { path: 'classifications', component: ClassificationManagement },
  { path: 'ingredient-allergens', component: IngredientAllergens },
  { path: 'category-requests', component: AdminCategoryRequests, canActivate: [adminGuard], },
  { path: 'reports', component: AdminContentReports, canActivate: [adminGuard] },
  { path: 'notifications', component: NotificationList, canActivate: [adminGuard], data: { administration: true },},
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class AdminModule {}