import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { authGuard } from '../auth/auth.guard';
import { CreateRecipe } from './create-recipe/create-recipe';
import { RecipeDetail } from './recipe-detail/recipe-detail';

// Routes for recipe creation, editing and details
const routes: Routes = [
  {
    path: 'new',
    component: CreateRecipe,
    canActivate: [authGuard]
  },
  {
    path: ':id/edit',
    component: CreateRecipe,
    canActivate: [authGuard]
  },
  {
    path: ':id',
    component: RecipeDetail
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class RecipeModule {}
