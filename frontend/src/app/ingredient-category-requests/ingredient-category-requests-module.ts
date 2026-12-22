import { NgModule } from '@angular/core';
import { RouterModule, type Routes } from '@angular/router';

import { authGuard } from '../auth/auth.guard';
import { SubmitCategoryRequest } from './submit-category-request/submit-category-request';
import { CategoryRequestDetail } from './category-request-detail/category-request-detail';

const routes: Routes = [
  {
    path: 'new',
    component: SubmitCategoryRequest,
    canActivate: [authGuard],
  },
  {
    path: ':id',
    component: CategoryRequestDetail,
    canActivate: [authGuard],
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class IngredientCategoryRequestsModule {}