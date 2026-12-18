import { AuthService } from '../../auth/auth.service';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { UserService } from '../user.service';

// Displays a user profile and its loading state.
@Component({
  selector: 'app-user-profile',
  imports: [RouterLink],
  templateUrl: './user-profile.html',
  styleUrl: './user-profile.css',
})
export class UserProfile {

  // ===== Dependencies and identity =====

  private readonly authService = inject(AuthService);

  protected readonly currentUser = this.authService.currentUser;

  private readonly userService = inject(UserService);


  // ===== Profile input and resource =====

  readonly id = input.required<string>();

  protected readonly profile = this.userService.loadProfile(this.id);

  protected readonly notFound = computed<boolean>(() => {
    const error = this.profile.error();
    return error instanceof HttpErrorResponse && error.status === 404;
  });
}
