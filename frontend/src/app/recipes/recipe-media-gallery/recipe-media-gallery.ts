import {
  Component,
  computed,
  inject,
  input,
  linkedSignal,
} from '@angular/core';

import {
  DomSanitizer,
  type SafeResourceUrl,
} from '@angular/platform-browser';

import { AuthService } from '../../auth/auth.service';
import { ReportRecipe } from '../../reports/report-recipe/report-recipe';
import type { RecipeDetailData } from '../recipe.model';

interface GalleryItem {
  url: string;
  kind: 'main' | 'photo' | 'video' | 'link';
  label: string;
}

// Displays recipe media and handles video playback.
@Component({
  selector: 'app-recipe-media-gallery',
  imports: [ReportRecipe],
  templateUrl: './recipe-media-gallery.html',
  styleUrl: './recipe-media-gallery.css',
})
export class RecipeMediaGallery {

  // ===== Inputs and dependencies =====

  readonly recipe = input.required<RecipeDetailData>();

  protected readonly currentUser = inject(AuthService).currentUser;

  private readonly sanitizer = inject(DomSanitizer);


  // ===== Gallery items =====

  protected readonly items = computed(() => {
    const recipe = this.recipe();
    const items: GalleryItem[] = [];

    if (recipe.mainPhotoUrl) {
      items.push({
        url: recipe.mainPhotoUrl,
        kind: 'main',
        label: 'Main photo',
      });
    }

    let number = 1;

    for (const url of recipe.additionalPhotoUrls) {
      items.push({
        url: url,
        kind: 'photo',
        label: 'Additional photo ' + number,
      });

      number++;
    }

    if (recipe.uploadedVideoUrl) {
      items.push({
        url: recipe.uploadedVideoUrl,
        kind: 'video',
        label: 'Preparation video',
      });
    } else if (recipe.videoUrl) {
      items.push({
        url: recipe.videoUrl,
        kind: 'link',
        label: 'Preparation video',
      });
    }

    return items;
  });


  // ===== Active media =====

  protected readonly selected = linkedSignal<
    { id: number; items: GalleryItem[] },
    string
  >({
    source: () => ({
      id: this.recipe().id,
      items: this.items(),
    }),

    computation: (source, previous) => {
      if (previous && previous.source.id === source.id) {
        for (const item of source.items) {
          if (item.url === previous.value) {
            return previous.value;
          }
        }
      }

      return source.items[0]?.url ?? '';
    },
  });

  protected readonly active = computed(() => {
    for (const item of this.items()) {
      if (item.url === this.selected()) {
        return item;
      }
    }

    return undefined;
  });


  // ===== Video =====

  protected readonly youtubeEmbed =
    computed<SafeResourceUrl | null>(() => {
      const item = this.active();

      if (!item || item.kind !== 'link') {
        return null;
      }

      try {
        const url = new URL(item.url);
        let id: string | null = null;

        if (url.hostname === 'youtu.be') {
          id = url.pathname.split('/')[1];
        } else if (
          ['youtube.com', 'www.youtube.com', 'm.youtube.com']
            .includes(url.hostname)
        ) {
          if (url.pathname === '/watch') {
            id = url.searchParams.get('v');
          } else if (/^\/(embed|shorts)\//.test(url.pathname)) {
            id = url.pathname.split('/')[2];
          }
        }

        if (id && /^[A-Za-z0-9_-]{11}$/.test(id)) {
          return this.sanitizer.bypassSecurityTrustResourceUrl(
            'https://www.youtube-nocookie.com/embed/' + id
          );
        }
      } catch {
        return null;
      }

      return null;
    });

  protected isDirectVideo(url: string): boolean {
    try {
      return /\.mp4$/i.test(new URL(url).pathname);
    } catch {
      return false;
    }
  }
}
