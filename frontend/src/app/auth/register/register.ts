import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormField, form, required, email, minLength, maxLength, validate, validateAsync } from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';

import { AuthService } from '../auth.service';
import { MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH, validatePassword, validatePasswordConfirmation } from '../password-validation';
import type { RegisterUserData } from '../auth.model';
import { getHttpErrorMessage } from '../../shared/http-error-message';

// Handles registration and identifier availability checks.
@Component({
  selector: 'app-register',
  imports: [FormField, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {

  // ===== Dependencies =====

  private readonly authService = inject(AuthService);


  // ===== Form data and validation =====

  private readonly model = signal<RegisterUserData>({
    username: '',
    email: '',
    password: '',
    confirmPassword: '',
  });

  protected readonly registerForm = form(this.model, (path) => {
    required(path.username, { message: 'Username is required.' });
    maxLength(path.username, 255, { message: 'Username cannot exceed 255 characters.' });

    required(path.email, { message: 'Email is required.' });
    email(path.email, { message: 'Invalid email address.' });
    maxLength(path.email, 255, { message: 'Email cannot exceed 255 characters.' });

    required(path.password, { message: 'Password is required.' });
    minLength(path.password, MIN_PASSWORD_LENGTH, { message: 'Password must contain at least 7 characters.' });

    maxLength(path.password, MAX_PASSWORD_LENGTH, { message: 'Password cannot exceed 72 characters.' });

    required(path.confirmPassword, { message: 'Please confirm your password.' });

    validate(path.username, ({ value }) => {
      if (value().length > 0 && value().trim().length === 0) {
        return {
          kind: 'blank',
          message: 'Username cannot be blank.',
        };
      }
      if (value().includes('@')) {
        return {
          kind: 'invalidUsername',
          message: 'Username cannot contain @.',
        };
      }

      return null;
    });

    validate(path.password, ({ value }) => validatePassword(value()));

    validate(path.confirmPassword, ({ value, valueOf }) => validatePasswordConfirmation(value(), valueOf(path.password)));

    validateAsync(path.username, {
      params: ({ value }) => value().trim(),

      factory: (username) => rxResource({
        params: () => username(),
        stream: ({ params }) => this.authService.checkIdentifier(params),
      }),

      onSuccess: (exists: boolean) => {
        if (exists) {
          return {
            kind: 'usernameTaken',
            message: 'Username already exists.',
          };
        }

        return null;
      },

      onError: () => ({
        kind: 'serverError',
        message: 'Could not verify username.',
      }),
    });

    validateAsync(path.email, {
      params: ({ value }) => value().trim(),

      factory: (emailAddress) => rxResource({
        params: () => emailAddress(),
        stream: ({ params }) => this.authService.checkIdentifier(params),
      }),

      onSuccess: (exists: boolean) => {
        if (exists) {
          return {
            kind: 'emailTaken',
            message: 'Email already exists.',
          };
        }

        return null;
      },

      onError: () => ({
        kind: 'serverError',
        message: 'Could not verify email.',
      }),
    });
  });


  // ===== View state =====

  protected readonly pending = signal<boolean>(false);
  protected readonly saveError = signal<string | null>(null);
  protected readonly registered = signal<boolean>(false);


  // ===== Form submission =====

  protected submit(event: Event): void {
    event.preventDefault();

    if (!this.registerForm().valid() || this.pending() || this.registered()) {
      return;
    }

    const data: RegisterUserData = {
      username: this.model().username.trim(),
      email: this.model().email.trim(),
      password: this.model().password,
      confirmPassword: this.model().confirmPassword,
    };

    this.pending.set(true);
    this.saveError.set(null);

    this.authService.register(data).subscribe({
      next: () => {
        this.pending.set(false);
        this.registered.set(true);

        this.model.set({
          username: '',
          email: '',
          password: '',
          confirmPassword: '',
        });
      },
      error: (error: HttpErrorResponse) => {
        if (error.status === 400 || error.status === 409) {
          this.saveError.set(getHttpErrorMessage(error, 'Invalid registration data.'));
        } else if (error.status === 503) {
          this.saveError.set('Could not send activation email. Please try again.');
        } else {
          this.saveError.set('Could not register account.');
        }

        this.pending.set(false);
      },
    });
  }
}
