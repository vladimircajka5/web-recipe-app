import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { profileOwnerGuard } from '../auth/profile-owner.guard';
import { EditProfile } from './edit-profile/edit-profile';
import { PublishedRecipes } from './published-recipes/published-recipes';
import { UserProfile } from './user-profile/user-profile';

// Routes for user profiles and published recipes
const routes: Routes = [
  {
    path: ':id/edit',
    component: EditProfile,
    canActivate: [profileOwnerGuard]
  },
  {
    path: ':id/recipes',
    component: PublishedRecipes
  },
  {
    path: ':id',
    component: UserProfile
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class UserModule {}
