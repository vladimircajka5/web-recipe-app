import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { authGuard } from '../auth/auth.guard';
import { CreateRecipe } from './create-recipe/create-recipe';
import { RecipeDetail } from './recipe-detail/recipe-detail';
import { RecipeMap } from './recipe-map/recipe-map';

// Routes for recipe creation, editing, modification and details
const routes: Routes = [
  {
    path: 'new',
    component: CreateRecipe,
    canActivate: [authGuard],
    data: { mode: 'create' }
  },
  {
    path: 'map',
    component: RecipeMap,
  },
  {
    path: ':id/edit',
    component: CreateRecipe,
    canActivate: [authGuard],
    data: { mode: 'edit' }
  },
  {
    path: ':id/modify',
    component: CreateRecipe,
    canActivate: [authGuard],
    data: { mode: 'modify' }
  },
  {
    path: ':id',
    component: RecipeDetail
  },
];

@NgModule({ imports: [RouterModule.forChild(routes)] })
export class RecipeModule {}