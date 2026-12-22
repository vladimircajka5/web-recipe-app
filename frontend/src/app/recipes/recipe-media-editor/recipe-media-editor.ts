import { Component, computed, input, signal, type OnInit, type OnDestroy } from '@angular/core';

import type { RecipeMediaFiles } from '../recipe.model';

interface SelectedMedia {
  url: string;
  file: File | null;
}

// Manages selected photos, videos and external video links.
@Component({
  selector: 'app-recipe-media-editor',
  templateUrl: './recipe-media-editor.html',
  styleUrl: './recipe-media-editor.css',
})
export class RecipeMediaEditor implements OnInit, OnDestroy {

  // ===== Inputs =====

  readonly busy = input(false);
  readonly photosOnly = input(false);
  readonly allowPhotoSelection = input(true);


  readonly initialPhotos = input<readonly string[]>([]);
  readonly initialVideoUrl = input<string | null>(null);
  readonly initialUploadedVideoUrl = input<string | null>(null);


  // ===== Media state =====

  protected readonly photos = signal<SelectedMedia[]>([]);
  protected readonly video = signal<SelectedMedia | null>(null);
  protected readonly link = signal('');
  protected readonly error = signal<string | null>(null);


  // ===== Validation =====

  readonly valid = computed<boolean>(() => {
    const link = this.link().trim();

    if (!link) {
      return true;
    }

    if (this.video() || link.length > 2048) {
      return false;
    }

    try {
      const url = new URL(link);

      return (url.protocol === 'http:' || url.protocol === 'https:') && !url.username && !url.password && !!url.hostname;
    } catch {
      return false;
    }
  });


  // ===== Initialization =====

  ngOnInit(): void {
    const photos: SelectedMedia[] = [];

    for (const url of this.initialPhotos()) {
      photos.push({
        url: url,
        file: null,
      });
    }

    this.photos.set(photos);

    if (this.photosOnly()) {
      return;
    }

    const videoUrl = this.initialUploadedVideoUrl();

    if (videoUrl) {
      this.video.set({
        url: videoUrl,
        file: null,
      });
    } else {
      this.link.set(this.initialVideoUrl() ?? '');
    }
  }


  // ===== Photos =====

  protected choosePhotos(event: Event): void {
    this.addPhotos(this.readSelectedFiles(event));
  }

  protected dropPhotos(event: DragEvent): void {
    this.addPhotos(this.readDroppedFiles(event));
  }

  private addPhotos(files: File[]): void {
    if (this.busy() || !this.allowPhotoSelection() || files.length === 0) {
      return;
    }

    this.error.set(null);

    if (!this.photosOnly() && this.photos().length + files.length > 11) {
      this.error.set('Up to 11 photographs are allowed.');
      return;
    }

    for (const file of files) {
      if ((file.type !== 'image/jpeg' && file.type !== 'image/png') || file.size === 0 || file.size > 5 * 1024 * 1024) {
        this.error.set('Choose JPEG or PNG images up to 5 MB each.');
        return;
      }
    }

    const photos = [...this.photos()];

    for (const file of files) {
      photos.push(this.createPreview(file));
    }

    this.photos.set(photos);
  }

  protected removePhoto(index: number): void {
    const photos = [...this.photos()];

    this.releasePreview(photos[index]);

    photos.splice(index, 1);

    this.photos.set(photos);
    this.error.set(null);
  }


  // ===== Video =====

  protected chooseVideo(event: Event): void {
    this.addVideo(this.readSelectedFiles(event));
  }

  protected dropVideo(event: DragEvent): void {
    this.addVideo(this.readDroppedFiles(event));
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

    if (file.type !== 'video/mp4' || file.size === 0 || file.size > 25 * 1024 * 1024) {
      this.error.set('Choose an MP4 file up to 25 MB.');
      return;
    }

    this.removeVideo();

    this.video.set(this.createPreview(file));

    this.link.set('');
  }

  protected removeVideo(): void {
    const video = this.video();

    this.releasePreview(video);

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

  retainedVideoUrl(): string | null {
    const video = this.video();

    return video && !video.file ? video.url : null;
  }

  retainedPhotoUrls(): string[] {
    const urls: string[] = [];

    for (const photo of this.photos()) {
      if (!photo.file) {
        urls.push(photo.url);
      }
    }

    return urls;
  }

  photoFiles(): File[] {
    const files: File[] = [];

    for (const photo of this.photos()) {
      if (photo.file) {
        files.push(photo.file);
      }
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


  // ===== Shared media operations =====

  private readSelectedFiles(event: Event): File[] {
    const control = event.target;

    if (!(control instanceof HTMLInputElement)) {
      return [];
    }
    const files = Array.from(control.files ?? []);

    control.value = '';

    return files;
  }

  private readDroppedFiles(event: DragEvent): File[] {
    event.preventDefault();

    return Array.from(event.dataTransfer?.files ?? []);
  }

  private createPreview(file: File): SelectedMedia {
    return { url: URL.createObjectURL(file), file };
  }

  private releasePreview(media: SelectedMedia | null): void {
    if (media?.file) {
      URL.revokeObjectURL(media.url);
    }
  }


  // ===== Cleanup =====

  clearPhotos(): void {
    for (const photo of this.photos()) {
      this.releasePreview(photo);
    }

    this.photos.set([]);
    this.error.set(null);
  }

  ngOnDestroy(): void {
    this.clearPhotos();
    this.releasePreview(this.video());
  }
}
