import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { Login } from './login/login';
import { Register } from './register/register';
import { ActivateAccount } from './activate-account/activate-account';
import { ChangePassword } from './change-password/change-password';
import { authGuard } from './auth.guard';

const routes: Routes = [
  {
    path: 'login',
    component: Login
  },
  {
    path: 'register',
    component: Register
  },
  {
    path: 'activate-account',
    component: ActivateAccount
  },
  {
    path: 'change-password',
    component: ChangePassword,
    canActivate: [authGuard]
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class AuthModule {}