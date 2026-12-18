import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

// Restricts profile editing to its owner.
export const profileOwnerGuard: CanActivateFn = (route) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const user = authService.currentUser();

  if (user === null) {
    return router.createUrlTree(['/login']);
  }

  if (String(user.id) === route.paramMap.get('id')) {
    return true;
  }

  return router.createUrlTree(['/users', user.id]);
};
