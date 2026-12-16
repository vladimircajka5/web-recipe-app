import { Routes } from '@angular/router';
import { Home } from './home/home';
import { RecipeDetail } from './recipes/recipe-detail/recipe-detail';
import { EditProfile } from './users/edit-profile/edit-profile';
import { UserProfile } from './users/user-profile/user-profile';
import { PublishedRecipes } from './users/published-recipes/published-recipes';
import { CreateRecipe } from './recipes/create-recipe/create-recipe';
import { Register } from './auth/register/register';
import { Login } from './auth/login/login';
import { authGuard, roleGuard } from './auth/auth.guard';
import { profileOwnerGuard } from './auth/profile-owner.guard';
import { MyReports } from './reports/my-reports/my-reports';
import { ActivateAccount } from './auth/activate-account/activate-account';
import { ChangePassword } from './auth/change-password/change-password';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'register', component: Register },
  { path: 'login', component: Login },
  { path: 'activate-account', component: ActivateAccount },
  { path: 'recipes/new',  component: CreateRecipe,  canActivate: [authGuard],},
  { path: 'recipes/:id', component: RecipeDetail },
  { path: 'users/:id/edit', component: EditProfile, canActivate: [profileOwnerGuard],},
  { path: 'users/:id/recipes', component: PublishedRecipes },
  { path: 'users/:id/reports', component: MyReports, canActivate: [profileOwnerGuard] },
  { path: 'users/:id', component: UserProfile },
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
    loadChildren: () =>
      import('./admin/admin-module')
        .then((module) => module.AdminModule),
  },
  {
  path: 'change-password',
  component: ChangePassword,
  canActivate: [authGuard],
},
];
