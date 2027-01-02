import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { SaveShoppingListData, ShoppingListDto } from './shopping-list.model';

@Injectable({ providedIn: 'root' })
export class ShoppingListService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiHost}/api/shopping-lists`;

  loadLists() {
    return httpResource<ShoppingListDto[]>(() => this.apiUrl);
  }

  loadList(id: Signal<number | undefined>) {
    return httpResource<ShoppingListDto>(() => {
      const listId = id();
      return listId === undefined ? undefined : `${this.apiUrl}/${listId}`;
    });
  }

  createList(data: SaveShoppingListData): Observable<ShoppingListDto> {
    return this.http.post<ShoppingListDto>(this.apiUrl, data);
  }

  updateList(id: number, data: SaveShoppingListData): Observable<ShoppingListDto> {
    return this.http.put<ShoppingListDto>(`${this.apiUrl}/${id}`, data);
  }
}