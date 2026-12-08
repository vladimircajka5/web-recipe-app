import { inject } from '@angular/core';
import { type CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

export const adminGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const user = authService.currentUser();

  if (user === null) {
    return router.createUrlTree(['/login']);
  }

  if (user.roles.includes('ROLE_ADMIN')) {
    return true;
  }

  return router.createUrlTree(['/users', user.id]);
};