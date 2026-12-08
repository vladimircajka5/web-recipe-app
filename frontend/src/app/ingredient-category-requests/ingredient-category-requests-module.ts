import { NgModule } from '@angular/core';
import { RouterModule, type Routes } from '@angular/router';

import { authGuard } from '../auth/auth.guard';
import { SubmitCategoryRequest } from './submit-category-request/submit-category-request';

const routes: Routes = [
  {
    path: 'new',
    component: SubmitCategoryRequest,
    canActivate: [authGuard],
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class IngredientCategoryRequestsModule {}