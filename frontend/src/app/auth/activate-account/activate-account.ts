import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthService } from '../auth.service';

// Activates an account using the token from the email link.
@Component({
  selector: 'app-activate-account',
  imports: [RouterLink],
  templateUrl: './activate-account.html',
  styleUrl: './activate-account.css',
})
export class ActivateAccount {

  // ===== Dependencies =====

  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);


  // ===== View state =====

  protected readonly pending = signal(true);
  protected readonly activated = signal(false);
  protected readonly errorMessage = signal<string | null>(null);


  // ===== Account activation =====

  constructor() {
    const token = this.route.snapshot.queryParamMap.get('token');

    if (!token) {
      this.errorMessage.set('Invalid activation link.');
      this.pending.set(false);
      return;
    }

    this.authService.activateAccount(token).subscribe({
      next: () => {
        this.activated.set(true);
        this.pending.set(false);
      },

      error: (error: HttpErrorResponse) => {
        if (error.status === 400) {
          this.errorMessage.set(
            'Invalid or expired activation link.'
          );
        } else {
          this.errorMessage.set(
            'Could not activate your account. Please try again.'
          );
        }

        this.pending.set(false);
      },
    });
  }
}
