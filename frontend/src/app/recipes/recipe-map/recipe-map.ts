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
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EMPTY, Subject, catchError, of, switchMap, timer } from 'rxjs';

import { RecipeService } from '../recipe.service';
import type {
  RecipeMapLocationDto,
  RecipeMapMode,
  RecipeMapFilters,
  MapLocation,
} from '../recipe.model';
import { RecipeMapFilterControls } from '../recipe-map-filters/recipe-map-filters';
import { SearchField } from '../../shared/search-field/search-field';

interface RecipeMapGroup {
  latitude: number;
  longitude: number;
  recipes: RecipeMapLocationDto[];
}

@Component({
  selector: 'app-recipe-map',
  imports: [RouterLink, SearchField, RecipeMapFilterControls],
  templateUrl: './recipe-map.html',
  styleUrl: './recipe-map.css',
  host: { '(document:click)': 'onDocumentClick($event)', },
})
export class RecipeMap implements AfterViewInit {
  private readonly recipeService = inject(RecipeService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly mapElement = viewChild.required<ElementRef<HTMLDivElement>>('map');
  private readonly searchContainer = viewChild.required<ElementRef<HTMLDivElement>>('searchContainer');

  protected readonly mode = signal<RecipeMapMode>('AUTHOR_REGION');
  protected readonly filters = signal<RecipeMapFilters>({});
  protected readonly locations = this.recipeService.loadMapLocations(this.mode, this.filters, );
  protected readonly selectedGroup = signal<RecipeMapGroup | null>(null);
  
  protected readonly searchText = signal('');
  protected readonly suggestionsOpen = signal(false);
  protected readonly suggestions = signal<MapLocation[]>([]);
  protected readonly searchLoading = signal(false);
  protected readonly searchError = signal(false);

  private readonly searchQuery = new Subject<string>();

  protected readonly hasNoLocations = computed(
    () =>
      this.locations.hasValue() &&
      !this.locations.isLoading() &&
      this.locations.value().length === 0,
  );

  protected readonly hasActiveFilters = computed(
    () => Object.keys(this.filters()).length > 0,
  );

  private readonly mapInstance = signal<L.Map | null>(null);
  private markerLayer?: L.LayerGroup;

  constructor() {
    this.searchQuery.pipe(
        switchMap((query) => {
          if (query.length < 3) {
            return EMPTY;
          }

          return timer(500).pipe(
            switchMap(() =>
              this.recipeService.searchMapLocations(query)
            ),
            catchError(() => {
              this.searchError.set(true);
              return of<MapLocation[]>([]);
            }),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((locations) => {
        this.suggestions.set(locations);
        this.searchLoading.set(false);
      });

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

  protected applyFilters(filters: RecipeMapFilters): void {
    this.selectedGroup.set(null);
    this.filters.set(filters);
  }

  protected retry(): void {
    this.selectedGroup.set(null);
    this.locations.reload();
  }

  protected onSearchChange(value: string): void {
    const query = value.trim();

    this.searchText.set(value);
    this.suggestions.set([]);
    this.searchError.set(false);
    this.suggestionsOpen.set(query.length >= 3);
    this.searchLoading.set(query.length >= 3);

    this.searchQuery.next(query);
  }

  protected selectLocation(location: MapLocation): void {
    const map = this.mapInstance();

    if (!map) {
      return;
    }

    this.searchText.set(this.locationLabel(location));
    this.closeSuggestions();
    this.selectedGroup.set(null);

    if (location.extent?.length === 4) {
      const [west, north, east, south] = location.extent;

      if (
        location.extent.every(Number.isFinite) &&
        west < east &&
        south < north &&
        west >= -180 &&
        east <= 180 &&
        south >= -90 &&
        north <= 90
      ) {
        map.flyToBounds(
          [
            [south, west],
            [north, east],
          ],
          {
            padding: [24, 24],
            maxZoom: 12,
          },
        );

        return;
      }
    }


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
    this.searchLoading.set(false);
    this.searchError.set(false);
    this.suggestions.set([]);
    this.searchQuery.next('');
  }

  protected onDocumentClick(event: MouseEvent): void {
    if (!this.suggestionsOpen()) {
      return;
    }

    if (
      event.target instanceof Node &&
      !this.searchContainer().nativeElement.contains(event.target)
    ) {
      this.closeSuggestions();
    }
  }

  protected retrySearchLocations(): void {
    this.onSearchChange(this.searchText());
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