import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { PantryItemDto, SavePantryItemData } from './pantry.model';

@Injectable({ providedIn: 'root' })
export class PantryService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiHost}/api/pantry`;

  loadInventory(enabled?: Signal<boolean>) {
    return httpResource<PantryItemDto[]>(() =>
      enabled?.() === false ? undefined : this.apiUrl,
    );
  }

  addItem(data: SavePantryItemData): Observable<PantryItemDto> {
    return this.http.post<PantryItemDto>(this.apiUrl, data);
  }

  updateItem(id: number, data: SavePantryItemData): Observable<PantryItemDto> {
    return this.http.put<PantryItemDto>(`${this.apiUrl}/${id}`, data);
  }

  deleteItem(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
