import {
  AfterViewInit,
  Component,
  DestroyRef,
  ElementRef,
  computed,
  effect,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { RouterLink } from '@angular/router';
import * as L from 'leaflet';

import { RecipeService } from '../recipe.service';
import type { RecipeMapLocationDto, RecipeMapMode, MapLocation, } from '../recipe.model';
import { SearchField } from '../../shared/search-field/search-field';

interface RecipeMapGroup {
  latitude: number;
  longitude: number;
  recipes: RecipeMapLocationDto[];
}

@Component({
  selector: 'app-recipe-map',
  imports: [RouterLink, SearchField],
  templateUrl: './recipe-map.html',
  styleUrl: './recipe-map.css',
})
export class RecipeMap implements AfterViewInit {
  private readonly recipeService = inject(RecipeService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly mapElement =
    viewChild.required<ElementRef<HTMLDivElement>>('map');

  protected readonly mode = signal<RecipeMapMode>('AUTHOR_REGION');
  protected readonly locations = this.recipeService.loadMapLocations(this.mode);
  protected readonly selectedGroup = signal<RecipeMapGroup | null>(null);
  protected readonly searchLocations = this.recipeService.loadSearchLocations();
  protected readonly searchText = signal('');
  protected readonly suggestionsOpen = signal(false);

  protected readonly suggestions = computed(() => {
    const query = this.searchText().trim().toLowerCase();

    if (!query || !this.searchLocations.hasValue()) {
      return [];
    }

    return this.searchLocations.value()
      .filter((location) =>
        location.name.toLowerCase().includes(query) ||
        location.country.toLowerCase().includes(query)
      )
      .slice(0, 8);
  });

  protected readonly hasNoLocations = computed(
    () =>
      this.locations.hasValue() &&
      !this.locations.isLoading() &&
      this.locations.value().length === 0,
  );

  private readonly mapInstance = signal<L.Map | null>(null);
  private markerLayer?: L.LayerGroup;

  constructor() {
    effect(() => {
      const map = this.mapInstance();
      const loading = this.locations.isLoading();
      const locations = this.locations.hasValue()
        ? this.locations.value()
        : null;

      if (!map || !this.markerLayer) {
        return;
      }

      this.markerLayer.clearLayers();

      if (loading || locations === null) {
        return;
      }

      const groups = this.groupLocations(locations);

      for (const group of groups) {
        const marker = L.circleMarker(
          [group.latitude, group.longitude],
          {
            radius: 8,
            color: '#7d3440',
            fillColor: '#b6545e',
            fillOpacity: 0.9,
            weight: 2,
          },
        );

        if (group.recipes.length > 1) {
          marker.bindTooltip(String(group.recipes.length), {
            permanent: true,
            direction: 'top',
          });
        }

        marker.on('click', () => this.selectedGroup.set(group));
        marker.addTo(this.markerLayer);
      }

      if (groups.length === 1) {
        map.setView([groups[0].latitude, groups[0].longitude], 9);
      } else if (groups.length > 1) {
        const bounds = L.latLngBounds(
          groups.map((group) => L.latLng(group.latitude, group.longitude)),
        );

        map.fitBounds(bounds, {
          padding: [24, 24],
          maxZoom: 12,
        });
      }
    });
  }

  ngAfterViewInit(): void {
    const map = L.map(this.mapElement().nativeElement).setView([25, 10], 2);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    }).addTo(map);

    this.markerLayer = L.layerGroup().addTo(map);
    this.mapInstance.set(map);

    this.destroyRef.onDestroy(() => map.remove());
  }

  protected setMode(mode: RecipeMapMode): void {
    if (mode === this.mode()) {
      return;
    }

    this.selectedGroup.set(null);
    this.mode.set(mode);
  }

  protected retry(): void {
    this.selectedGroup.set(null);
    this.locations.reload();
  }

  protected onSearchChange(value: string): void {
    this.searchText.set(value);
    this.suggestionsOpen.set(value.trim().length > 0);
  }

  protected selectLocation(location: MapLocation): void {
    const map = this.mapInstance();

    if (!map) {
      return;
    }

    this.searchText.set(this.locationLabel(location));
    this.suggestionsOpen.set(false);
    this.selectedGroup.set(null);

    map.flyTo(
      [location.latitude, location.longitude],
      location.zoom,
    );
  }

  protected locationLabel(location: MapLocation): string {
    return location.type === 'COUNTRY'
      ? location.name
      : `${location.name}, ${location.country}`;
  }

  protected closeSuggestions(): void {
    this.suggestionsOpen.set(false);
  }

  protected retrySearchLocations(): void {
    this.searchLocations.reload();
  }

  protected originLabel(recipe: RecipeMapLocationDto): string {
    if (recipe.origin?.trim()) {
      return recipe.origin;
    }

    const structuredOrigin = [
      recipe.originCity,
      recipe.originRegion,
      recipe.originCountry,
    ]
      .filter((part): part is string => Boolean(part?.trim()))
      .join(', ');

    return structuredOrigin || 'Origin not provided';
  }

  private groupLocations(
    locations: readonly RecipeMapLocationDto[],
  ): RecipeMapGroup[] {
    const groups = new Map<string, RecipeMapGroup>();

    for (const recipe of locations) {
      const key = `${recipe.latitude.toFixed(6)},${recipe.longitude.toFixed(6)}`;
      const existing = groups.get(key);

      if (existing) {
        existing.recipes.push(recipe);
      } else {
        groups.set(key, {
          latitude: recipe.latitude,
          longitude: recipe.longitude,
          recipes: [recipe],
        });
      }
    }

    return [...groups.values()];
  }
}