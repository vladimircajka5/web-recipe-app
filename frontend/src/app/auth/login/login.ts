import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal, isDevMode } from '@angular/core';
import { FormField, form, required } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../auth.service';
import type { LoginData } from '../auth.model';
import { getHttpErrorMessage } from '../../shared/http-error-message';

// Handles sign-in and redirects authenticated users.
@Component({
  selector: 'app-login',
  imports: [FormField, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {

  // ===== Dependencies =====

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);


  // ===== Form data and validation =====

  private readonly model = signal<LoginData>({
    username: isDevMode() ? 'Hornet' : '',
    password: isDevMode() ? '1234567' : '',
  });

  protected readonly loginForm = form(this.model, (path) => {
    required(path.username, { message: 'Username or email is required.' });

    required(path.password, { message: 'Password is required.' });
  });


  // ===== View state =====

  protected readonly pending = signal<boolean>(false);
  protected readonly loginError = signal<string | null>(null);


  // ===== Form submission =====

  protected submit(event: Event): void {
    event.preventDefault();

    if (!this.loginForm().valid() || this.pending()) {
      return;
    }

    const data: LoginData = {
      username: this.model().username.trim(),
      password: this.model().password,
    };

    this.pending.set(true);
    this.loginError.set(null);

    this.authService.login(data).subscribe({
      next: () => {
        this.pending.set(false);

        this.model.set({
          username: '',
          password: '',
        });

        this.router.navigate(['/']);
      },
      error: (error: HttpErrorResponse) => {
        if (error.status === 401 || error.status === 400) {
          this.loginError.set(getHttpErrorMessage(error, 'Invalid login credentials.'));
        } else {
          this.loginError.set('Could not sign in.');
        }

        this.pending.set(false);
      },
    });
  }
}
