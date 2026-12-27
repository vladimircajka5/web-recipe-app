import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, effect, inject, input, signal, type OnDestroy } from '@angular/core';
import { FormField, form, maxLength, required } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../auth/auth.service';
import { UserService } from '../user.service';
import type { UpdateUserProfileData } from '../user.model';
import { getHttpErrorMessage } from '../../shared/http-error-message';

interface ProfileFormData {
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
export class EditProfile implements OnDestroy {

  // ===== Dependencies =====

  private readonly userService = inject(UserService);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);


  // ===== Profile input and resource =====

  readonly id = input.required<string>();

  protected readonly profile = this.userService.loadProfile(this.id);


  // ===== Form data and validation =====

  private readonly model = signal<ProfileFormData>({
    region: '',
    biography: '',
  });

  protected readonly form = form(this.model, (path) => {
    required(path.region, { message: 'Region is required.' });
    maxLength(path.region, 255);
    maxLength(path.biography, 2000);
  });


  // ===== Profile picture =====

  private readonly selectedPicture = signal<File | null>(null);
  private readonly previewUrl = signal<string | null>(null);
  protected readonly removeProfilePicture = signal<boolean>(false);
  protected readonly pictureError = signal<string | null>(null);

  protected readonly pictureUrl = computed<string | null>(() => {
    if (this.removeProfilePicture()) {
      return null;
    }

    if (this.previewUrl() !== null) {
      return this.previewUrl();
    }

    return this.profile.hasValue() ? this.profile.value().profilePictureUrl : null;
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
          region: user.region ?? '',
          biography: user.biography ?? '',
        });
      }
    });
  }


  // ===== Picture selection =====

  protected choosePicture(event: Event): void {
    const control = event.target;

    if (!(control instanceof HTMLInputElement) || this.pending()) {
      return;
    }

    const file = control.files?.[0];
    control.value = '';

    if (file) {
      this.selectPicture(file);
    }
  }

  protected dropPicture(event: DragEvent): void {
    event.preventDefault();

    if (this.pending()) {
      return;
    }

    const files = event.dataTransfer?.files;

    if (!files || files.length === 0) {
      return;
    }

    if (files.length !== 1) {
      this.pictureError.set('Choose one profile picture.');
      return;
    }

    this.selectPicture(files[0]);
  }

  private selectPicture(file: File): void {
    this.pictureError.set(null);

    if ((file.type !== 'image/jpeg' && file.type !== 'image/png') || file.size === 0 || file.size > 5 * 1024 * 1024) {
      this.pictureError.set('Choose a JPEG or PNG image up to 5 MB.');
      return;
    }

    this.releasePreview();
    this.selectedPicture.set(file);
    this.previewUrl.set(URL.createObjectURL(file));
    this.removeProfilePicture.set(false);
  }

  protected removePicture(): void {
    this.releasePreview();
    this.selectedPicture.set(null);
    this.removeProfilePicture.set(true);
    this.pictureError.set(null);
  }

  protected resetPicture(): void {
    this.releasePreview();
    this.selectedPicture.set(null);
    this.removeProfilePicture.set(false);
    this.pictureError.set(null);
  }

  private releasePreview(): void {
    const url = this.previewUrl();

    if (url !== null) {
      URL.revokeObjectURL(url);
      this.previewUrl.set(null);
    }
  }

  ngOnDestroy(): void {
    this.releasePreview();
  }


  // ===== Form submission =====

  protected submit(event: Event): void {
    event.preventDefault();

    if (!this.form().valid() || this.pending() || this.pictureError()) {
      return;
    }

    this.pending.set(true);
    this.saveError.set(null);

    const data: UpdateUserProfileData = {
      removeProfilePicture: this.removeProfilePicture(),
      region: this.model().region.trim(),
      biography: this.model().biography.trim() || null,
    };

    this.userService.updateProfile(this.id(), data, this.selectedPicture()).subscribe({
      next: (updatedUser) => {
        this.authService.updateProfilePicture(updatedUser.profilePictureUrl);

        this.router.navigate(['/users', updatedUser.id]);
      },
      error: (error: HttpErrorResponse) => {
        if (error.status === 400) {
          this.saveError.set(getHttpErrorMessage(error, 'Invalid profile data. Please check your entries.'));
        } else if (error.status === 403) {
          this.saveError.set('You can only edit your own profile.');
        } else if (error.status === 413) {
          this.saveError.set('The uploaded picture is too large.');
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
