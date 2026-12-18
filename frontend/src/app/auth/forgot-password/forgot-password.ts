import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  FormField,
  form,
  required,
  email,
  maxLength,
} from '@angular/forms/signals';
import { RouterLink } from '@angular/router';

import { AuthService } from '../auth.service';
import type { ForgotPasswordData } from '../auth.model';

// Requests a password reset email.
@Component({
  selector: 'app-forgot-password',
  imports: [FormField, RouterLink],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css',
})
export class ForgotPassword {

  // ===== Dependencies =====

  private readonly authService = inject(AuthService);


  // ===== Form data and validation =====

  private readonly model = signal<ForgotPasswordData>({
    email: '',
  });

  protected readonly forgotForm = form(this.model, (path) => {
    required(path.email, {
      message: 'Email is required.',
    });

    email(path.email, {
      message: 'Invalid email address.',
    });

    maxLength(path.email, 255, {
      message: 'Email cannot exceed 255 characters.',
    });
  });


  // ===== View state =====

  protected readonly pending = signal(false);
  protected readonly sent = signal(false);
  protected readonly saveError = signal<string | null>(null);


  // ===== Form submission =====

  protected submit(event: Event): void {
    event.preventDefault();

    if (
      !this.forgotForm().valid() ||
      this.pending() ||
      this.sent()
    ) {
      return;
    }

    const data: ForgotPasswordData = {
      email: this.model().email.trim(),
    };

    this.pending.set(true);
    this.saveError.set(null);

    this.authService.forgotPassword(data).subscribe({
      next: () => {
        this.pending.set(false);
        this.sent.set(true);

        this.model.set({
          email: '',
        });
      },

      error: (error: HttpErrorResponse) => {
        if (error.status === 400) {
          this.saveError.set(
            error.error?.message || 'Invalid email address.'
          );
        } else if (error.status === 503) {
          this.saveError.set(
            'Could not send reset email. Please try again.'
          );
        } else {
          this.saveError.set(
            'Could not request password reset.'
          );
        }

        this.pending.set(false);
      },
    });
  }
}
