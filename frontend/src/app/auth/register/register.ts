import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  FormField,
  form,
  required,
  email,
  minLength,
  maxLength,
  validate,
  validateAsync,
} from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';

import { AuthService } from '../auth.service';
import type { RegisterUserData } from '../auth.model';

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
    maxLength(path.username, 255, { message: 'Username cannot exceed 255 characters.', });

    required(path.email, { message: 'Email is required.' });
    email(path.email, { message: 'Invalid email address.' });
    maxLength(path.email, 255, { message: 'Email cannot exceed 255 characters.', });

    required(path.password, { message: 'Password is required.' });
    minLength(path.password, 7, { message: 'Password must contain at least 7 characters.', });

    maxLength(path.password, 72, { message: 'Password cannot exceed 72 characters.', });

    required(path.confirmPassword, { message: 'Please confirm your password.', });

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

    validate(path.password, ({ value }) => {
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

      return null;
    });

    validate(path.confirmPassword, ({ value, valueOf }) => {
      if (value().length > 0 && value() !== valueOf(path.password)) {
        return {
          kind: 'passwordMismatch',
          message: 'Passwords do not match.',
        };
      }
      return null;
    });

    validateAsync(path.username, {
      params: ({ value }) => value().trim(),

      factory: (username) => rxResource({
        params: () => username(),
        stream: ({ params }) =>
          this.authService.checkIdentifier(params),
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
        stream: ({ params }) =>
          this.authService.checkIdentifier(params),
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

  protected readonly pending = signal(false);
  protected readonly saveError = signal<string | null>(null);
  protected readonly registered = signal(false);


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
          this.saveError.set(
            error.error?.message || 'Invalid registration data.'
          );
        } else if (error.status === 503) {
          this.saveError.set(
            'Could not send activation email. Please try again.'
          );
        } else {
          this.saveError.set('Could not register account.');
        }

        this.pending.set(false);
      },
    });
  }
}
