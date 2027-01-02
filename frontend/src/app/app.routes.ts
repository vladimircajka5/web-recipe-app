import { Routes } from '@angular/router';

import { Home } from './home/home';
import { MyReports } from './reports/my-reports/my-reports';

import { authGuard, roleGuard } from './auth/auth.guard';
import { profileOwnerGuard } from './auth/profile-owner.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    component: Home
  },
  {
    path: 'search',
    loadComponent: () =>
      import('./recipes/recipe-search/recipe-search').then((module) => module.RecipeSearch),
  },
  {
    path: 'recipes',
    loadChildren: () => import('./recipes/recipe-module').then((module) => module.RecipeModule),
  },
  {
    path: 'users/:id/reports',
    component: MyReports,
    canActivate: [profileOwnerGuard]
  },
  {
    path: 'users',
    loadChildren: () => import('./users/user-module').then((module) => module.UserModule),
  },
  {
    path: 'ingredient-category-requests',
    loadChildren: () =>
      import(
        './ingredient-category-requests/ingredient-category-requests-module'
      ).then((module) => module.IngredientCategoryRequestsModule),
  },
  {
    path: 'notifications',
    loadChildren: () =>
      import('./notifications/notifications-module')
        .then((module) => module.NotificationsModule),
  },
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ROLE_ADMIN'] },
    runGuardsAndResolvers: 'always',
    loadChildren: () => import('./admin/admin-module').then((module) => module.AdminModule),
  },
  {
    path: 'pantry',
    canActivate: [authGuard],
    loadComponent: () => import('./pantry/pantry').then((module) => module.Pantry),
  },
  {
    path: 'shopping-lists',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./shopping-lists/shopping-lists').then((module) => module.ShoppingLists),
  },
  {
    path: 'shopping-lists/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./shopping-lists/shopping-list-detail/shopping-list-detail')
        .then((module) => module.ShoppingListDetail),
  },
  {
    path: '',
    loadChildren: () => import('./auth/auth-module').then((module) => module.AuthModule),
  },
];
