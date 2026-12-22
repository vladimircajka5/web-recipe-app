import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { FormField, form, maxLength, required } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../auth/auth.service';
import { UserService } from '../user.service';
import type { UpdateUserProfileData } from '../user.model';
import { getHttpErrorMessage } from '../../shared/http-error-message';

interface ProfileFormData {
  profilePictureUrl: string;
  region: string;
  biography: string;
}

// Loads and updates the current user profile.
@Component({
  selector: 'app-edit-profile',
  imports: [FormField, RouterLink],
  templateUrl: './edit-profile.html',
  styleUrl: './edit-profile.css',
})
export class EditProfile {

  // ===== Dependencies =====

  private readonly userService = inject(UserService);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);


  // ===== Profile input and resource =====

  readonly id = input.required<string>();

  protected readonly profile = this.userService.loadProfile(this.id);


  // ===== Form data and validation =====

  private readonly model = signal<ProfileFormData>({
    profilePictureUrl: '',
    region: '',
    biography: '',
  });

  protected readonly form = form(this.model, (path) => {
    required(path.region, { message: 'Region is required.' });
    maxLength(path.region, 255);
    maxLength(path.profilePictureUrl, 255);
    maxLength(path.biography, 2000);
  });


  // ===== View state =====

  protected readonly pending = signal<boolean>(false);
  protected readonly saveError = signal<string | null>(null);

  protected readonly notFound = computed<boolean>(() => {
    const error = this.profile.error();
    return error instanceof HttpErrorResponse && error.status === 404;
  });


  // ===== Initialization =====

  constructor() {
    effect(() => {
      if (this.profile.hasValue()) {
        const user = this.profile.value();

        this.model.set({
          profilePictureUrl: user.profilePictureUrl ?? '',
          region: user.region ?? '',
          biography: user.biography ?? '',
        });
      }
    });
  }


  // ===== Form submission =====

  protected submit(event: Event): void {
    event.preventDefault();

    if (!this.form().valid() || this.pending()) {
      return;
    }

    this.pending.set(true);
    this.saveError.set(null);

    const data: UpdateUserProfileData = {
      profilePictureUrl: this.model().profilePictureUrl.trim() || null,
      region: this.model().region.trim(),
      biography: this.model().biography.trim() || null,
    };

    this.userService.updateProfile(this.id(), data).subscribe({
      next: (updatedUser) => {
        this.authService.updateProfilePicture(updatedUser.profilePictureUrl);

        this.router.navigate(['/users', updatedUser.id]);
      },
      error: (error: HttpErrorResponse) => {
        if (error.status === 400) {
          this.saveError.set('Invalid profile data. Please check your entries.');
        } else if (error.status === 404) {
          this.saveError.set('User not found.');
        } else if (error.status === 422) {
          this.saveError.set(
            getHttpErrorMessage(
              error,
              'The region could not be resolved or is ambiguous. Enter a more specific region.'
            )
          );
        } else if (error.status === 503) {
          this.saveError.set(
            getHttpErrorMessage(
              error,
              'The location service is unavailable. Your profile was not updated. Try again later.'
            )
          );
        } else {
          this.saveError.set('Could not save profile changes.');
        }

        this.pending.set(false);
      },
    });
  }
}
