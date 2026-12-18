import {
  Component,
  computed,
  input,
  signal,
  type OnInit,
  type OnDestroy,
} from '@angular/core';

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

  readonly initialPhotos = input<readonly string[]>([]);
  readonly initialVideoUrl = input<string | null>(null);
  readonly initialUploadedVideoUrl = input<string | null>(null);


  // ===== Media state =====

  protected readonly photos = signal<SelectedMedia[]>([]);
  protected readonly video = signal<SelectedMedia | null>(null);
  protected readonly link = signal('');
  protected readonly error = signal<string | null>(null);


  // ===== Validation =====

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

    if (photos[index].file) {
      URL.revokeObjectURL(photos[index].url);
    }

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

    if (video?.file) {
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


  // ===== Cleanup =====

  ngOnDestroy(): void {
    for (const photo of this.photos()) {
      if (photo.file) {
        URL.revokeObjectURL(photo.url);
      }
    }

    const video = this.video();

    if (video?.file) {
      URL.revokeObjectURL(video.url);
    }
  }
}
