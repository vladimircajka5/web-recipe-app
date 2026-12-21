import {
  AfterViewInit,
  Component,
  DestroyRef,
  ElementRef,
  effect,
  inject,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';

import * as L from 'leaflet';

import type { RecipeOriginCoordinates } from '../recipe.model';

@Component({
  selector: 'app-recipe-origin-map',
  templateUrl: './recipe-origin-map.html',
  styleUrl: './recipe-origin-map.css',
})
export class RecipeOriginMap implements AfterViewInit {

  private readonly destroyRef = inject(DestroyRef);

  private readonly mapElement =
    viewChild.required<ElementRef<HTMLDivElement>>('map');

  readonly coordinates = input<RecipeOriginCoordinates | null>(null);

  readonly disabled = input(false);

  readonly coordinatesChange =
    output<RecipeOriginCoordinates | null>();

  private readonly mapInstance = signal<L.Map | null>(null);

  private marker?: L.CircleMarker;

  constructor() {
    effect(() => {
      const map = this.mapInstance();
      const coordinates = this.coordinates();

      if (!map) {
        return;
      }

      this.marker?.remove();
      this.marker = undefined;

      if (!coordinates) {
        return;
      }

      const position: L.LatLngTuple = [
        coordinates.latitude,
        coordinates.longitude,
      ];

      this.marker = L.circleMarker(position, {
        radius: 8,
        color: '#7d3440',
        fillColor: '#b6545e',
        fillOpacity: 0.9,
        weight: 2,
        interactive: false,
      }).addTo(map);

      if (!map.getBounds().contains(position)) {
        map.setView(position, 7);
      }
    });
  }

  ngAfterViewInit(): void {
    const coordinates = this.coordinates();

    const map = L.map(this.mapElement().nativeElement, {
      scrollWheelZoom: false,
    });

    if (coordinates) {
      map.setView(
        [coordinates.latitude, coordinates.longitude],
        7,
      );
    } else {
      map.setView([25, 10], 2);
    }

    L.tileLayer(
      'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
      {
        maxZoom: 19,
        attribution:
          '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
      },
    ).addTo(map);

    map.on('click', (event: L.LeafletMouseEvent) => {
      if (this.disabled()) {
        return;
      }

      const position = event.latlng.wrap();

      this.coordinatesChange.emit({
        latitude: Number(position.lat.toFixed(6)),
        longitude: Number(position.lng.toFixed(6)),
      });
    });

    this.mapInstance.set(map);

    this.destroyRef.onDestroy(() => map.remove());
  }

  protected clearLocation(): void {
    if (this.disabled()) {
      return;
    }

    this.coordinatesChange.emit(null);
  }
}