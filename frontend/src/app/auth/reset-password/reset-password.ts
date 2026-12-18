import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormField, form, required, minLength, maxLength, validate } from '@angular/forms/signals';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { AuthService } from '../auth.service';
import { MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH, validatePassword, validatePasswordConfirmation } from '../password-validation';
import type { ResetPasswordData } from '../auth.model';
import { getHttpErrorMessage } from '../../shared/http-error-message';

// Resets the password using the token from the email link.
@Component({
  selector: 'app-reset-password',
  imports: [FormField, RouterLink],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.css',
})
export class ResetPassword {

  // ===== Dependencies =====

  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);


  // ===== Reset token =====

  protected readonly token = this.route.snapshot.queryParamMap.get('token');


  // ===== Form data and validation =====

  private readonly model = signal<ResetPasswordData>({
    newPassword: '',
    confirmPassword: '',
  });

  protected readonly resetForm = form(this.model, (path) => {
    required(path.newPassword, { message: 'New password is required.' });

    minLength(path.newPassword, MIN_PASSWORD_LENGTH, { message: 'Password must contain at least 7 characters.' });

    maxLength(path.newPassword, MAX_PASSWORD_LENGTH, { message: 'Password cannot exceed 72 characters.' });

    required(path.confirmPassword, { message: 'Please confirm your new password.' });

    validate(path.newPassword, ({ value }) => validatePassword(value()));

    validate(path.confirmPassword, ({ value, valueOf }) => validatePasswordConfirmation(value(), valueOf(path.newPassword)));
  });


  // ===== View state =====

  protected readonly pending = signal<boolean>(false);
  protected readonly reset = signal<boolean>(false);
  protected readonly saveError = signal<string | null>(null);


  // ===== Form submission =====

  protected submit(event: Event): void {
    event.preventDefault();

    if (!this.token || !this.resetForm().valid() || this.pending() || this.reset()) {
      return;
    }

    this.pending.set(true);
    this.saveError.set(null);

    this.authService.resetPassword(this.token, this.model()).subscribe({
      next: () => {
        this.pending.set(false);
        this.reset.set(true);

        this.model.set({
          newPassword: '',
          confirmPassword: '',
        });

        this.authService.logout();
      },

      error: (error: HttpErrorResponse) => {
        if (error.status === 400) {
          this.saveError.set(getHttpErrorMessage(error, 'Invalid password reset data.'));
        } else {
          this.saveError.set('Could not reset password. Please try again.');
        }

        this.pending.set(false);
      },
    });
  }
}
