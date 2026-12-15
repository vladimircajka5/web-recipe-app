import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserManagement } from './user-management/user-management';
import { ClassificationManagement } from './classification-management/classification-management';
import { IngredientAllergens } from './ingredient-allergens/ingredient-allergens';
import { AdminCategoryRequests } from './ingredient-category-requests/admin-category-requests';
import { AdminContentReports } from './content-reports/admin-content-reports';
import { NotificationList } from '../notifications/notification-list/notification-list';
import { Administration } from './administration/administration';
const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    component: Administration
  },
  {
    path: 'classifications',
    component: ClassificationManagement
  },
  {
    path: 'ingredient-allergens',
    component: IngredientAllergens
  },
  {
    path: 'category-requests',
    component: AdminCategoryRequests
  },
  {
    path: 'reports',
    component: AdminContentReports
  },
  {
    path: 'notifications',
    component: NotificationList,
    data: { administration: true }
  },
  {
  path: 'users',
  component: UserManagement
},
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class AdminModule {}