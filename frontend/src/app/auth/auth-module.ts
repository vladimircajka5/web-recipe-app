import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { Login } from './login/login';
import { Register } from './register/register';
import { ActivateAccount } from './activate-account/activate-account';
import { ChangePassword } from './change-password/change-password';
import { ForgotPassword } from './forgot-password/forgot-password';
import { ResetPassword } from './reset-password/reset-password';

import { authGuard } from './auth.guard';

// Routes for authentication and account management.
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
  {
    path: 'forgot-password',
    component: ForgotPassword
  },
  {
    path: 'reset-password',
    component: ResetPassword
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class AuthModule {}
