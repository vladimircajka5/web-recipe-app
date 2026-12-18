import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

// Restricts access to authenticated users.
export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.currentUser() !== null) {
    return true;
  }

  return router.createUrlTree(['/login']);
};

// Restricts access to users with at least one required role.
export const roleGuard: CanActivateFn = (route) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const roles: unknown = route.data['roles'] ?? [];
  const user = authService.currentUser();

  if (user === null) {
    return router.createUrlTree(['/login']);
  }

  if (!Array.isArray(roles)) {
    return router.createUrlTree(['/']);
  }

  for (const role of roles as unknown[]) {
    if (typeof role === 'string' && user.roles.includes(role)) {
      return true;
    }
  }

  return router.createUrlTree(['/']);
};
