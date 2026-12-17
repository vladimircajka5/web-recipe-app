import {
  Component,
  computed,
  input,
  signal,
  type OnDestroy,
} from '@angular/core';

import type { RecipeMediaFiles } from '../recipe.model';

interface SelectedMedia {
  url: string;
  file: File;
}

@Component({
  selector: 'app-recipe-media-editor',
  templateUrl: './recipe-media-editor.html',
  styleUrl: './recipe-media-editor.css',
})
export class RecipeMediaEditor implements OnDestroy {

  readonly busy = input(false);
  readonly photosOnly = input(false);

  protected readonly photos = signal<SelectedMedia[]>([]);
  protected readonly video = signal<SelectedMedia | null>(null);
  protected readonly link = signal('');
  protected readonly error = signal<string | null>(null);

  readonly valid = computed(() => {

    const link = this.link().trim();

    if (!link) {
      return true;
    }

    if (this.video() || link.length > 2048) {
      return false;
    }

    try {

      const url = new URL(link);

      return (url.protocol === 'http:' || url.protocol === 'https:') &&
        !url.username && !url.password && !!url.hostname;

    } catch {
      return false;
    }
  });


  // ===== Photos =====

  protected choosePhotos(event: Event): void {

    const control = event.target as HTMLInputElement;

    if (control.files) {
      this.addPhotos(Array.from(control.files));
    }

    control.value = '';
  }

  protected dropPhotos(event: DragEvent): void {

    event.preventDefault();

    if (event.dataTransfer) {
      this.addPhotos(Array.from(event.dataTransfer.files));
    }
  }

  private addPhotos(files: File[]): void {

    if (this.busy() || files.length === 0) {
      return;
    }

    this.error.set(null);

    if (!this.photosOnly() &&
        this.photos().length + files.length > 11) {

      this.error.set('Up to 11 photographs are allowed.');
      return;
    }

    for (const file of files) {

      if (
        (file.type !== 'image/jpeg' && file.type !== 'image/png') ||
        file.size === 0 ||
        file.size > 5 * 1024 * 1024
      ) {

        this.error.set('Choose JPEG or PNG images up to 5 MB each.');
        return;
      }
    }

    const photos = [...this.photos()];

    for (const file of files) {

      photos.push({
        url: URL.createObjectURL(file),
        file: file,
      });
    }

    this.photos.set(photos);
  }

  protected removePhoto(index: number): void {

    const photos = [...this.photos()];

    URL.revokeObjectURL(photos[index].url);

    photos.splice(index, 1);

    this.photos.set(photos);
    this.error.set(null);
  }


  // ===== Video =====

  protected chooseVideo(event: Event): void {

    const control = event.target as HTMLInputElement;

    if (control.files) {
      this.addVideo(Array.from(control.files));
    }

    control.value = '';
  }

  protected dropVideo(event: DragEvent): void {

    event.preventDefault();

    if (event.dataTransfer) {
      this.addVideo(Array.from(event.dataTransfer.files));
    }
  }

  private addVideo(files: File[]): void {

    if (this.busy() || files.length === 0) {
      return;
    }

    this.error.set(null);

    if (files.length !== 1) {

      this.error.set('Select one video.');
      return;
    }

    const file = files[0];

    if (
      file.type !== 'video/mp4' ||
      file.size === 0 ||
      file.size > 25 * 1024 * 1024
    ) {

      this.error.set('Choose an MP4 file up to 25 MB.');
      return;
    }

    this.removeVideo();

    this.video.set({
      url: URL.createObjectURL(file),
      file: file,
    });

    this.link.set('');
  }

  protected removeVideo(): void {

    const video = this.video();

    if (video) {
      URL.revokeObjectURL(video.url);
    }

    this.video.set(null);
    this.error.set(null);
  }

  protected changeLink(value: string): void {
    this.link.set(value);
  }


  // ===== Request data =====

  videoUrl(): string | null {
    return this.link().trim() || null;
  }

  photoFiles(): File[] {

    const files: File[] = [];

    for (const photo of this.photos()) {
      files.push(photo.file);
    }

    return files;
  }

  files(): RecipeMediaFiles {

    const photos = this.photoFiles();

    return {
      mainPhoto: photos[0] ?? null,
      additionalPhotos: photos.slice(1),
      video: this.video()?.file ?? null,
    };
  }


  // ===== Cleanup =====

  ngOnDestroy(): void {

    for (const photo of this.photos()) {
      URL.revokeObjectURL(photo.url);
    }

    const video = this.video();

    if (video) {
      URL.revokeObjectURL(video.url);
    }
  }
}