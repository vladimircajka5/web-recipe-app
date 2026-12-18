import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  FormField,
  form,
  required,
  minLength,
  maxLength,
  validate,
} from '@angular/forms/signals';
import { RouterLink } from '@angular/router';

import { AuthService } from '../auth.service';
import type { ChangePasswordData } from '../auth.model';

// Handles password changes for authenticated users.
@Component({
  selector: 'app-change-password',
  imports: [FormField, RouterLink],
  templateUrl: './change-password.html',
  styleUrl: './change-password.css',
})
export class ChangePassword {

  // ===== Dependencies =====

  private readonly authService = inject(AuthService);

  protected readonly currentUser = this.authService.currentUser;


  // ===== Form data and validation =====

  private readonly model = signal<ChangePasswordData>({
    currentPassword: '',
    newPassword: '',
    confirmPassword: '',
  });

  protected readonly passwordForm = form(this.model, (path) => {
    required(path.currentPassword, {
      message: 'Current password is required.',
    });

    maxLength(path.currentPassword, 72, {
      message: 'Password cannot exceed 72 characters.',
    });

    required(path.newPassword, {
      message: 'New password is required.',
    });

    minLength(path.newPassword, 7, {
      message: 'Password must contain at least 7 characters.',
    });

    maxLength(path.newPassword, 72, {
      message: 'Password cannot exceed 72 characters.',
    });

    required(path.confirmPassword, {
      message: 'Please confirm your new password.',
    });

    validate(path.newPassword, ({ value, valueOf }) => {
      if (value().length > 0 && value().trim().length === 0) {
        return {
          kind: 'blank',
          message: 'Password cannot be blank.',
        };
      }

      if (new TextEncoder().encode(value()).length > 72) {
        return {
          kind: 'passwordLength',
          message: 'Password cannot exceed 72 bytes.',
        };
      }

      if (
        value().length > 0 &&
        value() === valueOf(path.currentPassword)
      ) {
        return {
          kind: 'samePassword',
          message: 'The new password must be different.',
        };
      }

      return null;
    });

    validate(path.confirmPassword, ({ value, valueOf }) => {
      if (
        value().length > 0 &&
        value() !== valueOf(path.newPassword)
      ) {
        return {
          kind: 'passwordMismatch',
          message: 'Passwords do not match.',
        };
      }

      return null;
    });
  });


  // ===== View state =====

  protected readonly pending = signal(false);
  protected readonly saveError = signal<string | null>(null);
  protected readonly changed = signal(false);


  // ===== Form submission =====

  protected submit(event: Event): void {
    event.preventDefault();

    if (
      !this.passwordForm().valid() ||
      this.pending() ||
      this.changed()
    ) {
      return;
    }

    this.pending.set(true);
    this.saveError.set(null);

    this.authService.changePassword(this.model()).subscribe({
      next: () => {
        this.pending.set(false);
        this.changed.set(true);

        this.model.set({
          currentPassword: '',
          newPassword: '',
          confirmPassword: '',
        });

        this.authService.logout();
      },

      error: (error: HttpErrorResponse) => {
        if (error.status === 400) {
          this.saveError.set(
            error.error?.message || 'Invalid password data.'
          );
        } else {
          this.saveError.set('Could not change password.');
        }

        this.pending.set(false);
      },
    });
  }
}
