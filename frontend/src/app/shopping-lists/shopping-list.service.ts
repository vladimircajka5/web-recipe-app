import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type {
  CreateShoppingListItemData,
  SaveShoppingListData,
  ShoppingListDto,
  ShoppingListItemDto,
  UpdateShoppingListItemData,
} from './shopping-list.model';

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

  archiveList(id: number): Observable<ShoppingListDto> {
    return this.http.put<ShoppingListDto>(`${this.apiUrl}/${id}/archive`, null);
  }

  undoArchive(id: number, archivedAt: string): Observable<ShoppingListDto> {
    return this.http.put<ShoppingListDto>(`${this.apiUrl}/${id}/archive/undo`, { archivedAt });
  }

  loadItems(id: Signal<number | undefined>) {
    return httpResource<ShoppingListItemDto[]>(() => {
      const listId = id();
      return listId === undefined ? undefined : this.itemsUrl(listId);
    });
  }

  addItem(listId: number, data: CreateShoppingListItemData): Observable<ShoppingListItemDto> {
    return this.http.post<ShoppingListItemDto>(this.itemsUrl(listId), data);
  }

  updateItem(
    listId: number,
    itemId: number,
    data: UpdateShoppingListItemData,
  ): Observable<ShoppingListItemDto> {
    return this.http.put<ShoppingListItemDto>(`${this.itemsUrl(listId)}/${itemId}`, data);
  }

  deleteItem(listId: number, itemId: number): Observable<void> {
    return this.http.delete<void>(`${this.itemsUrl(listId)}/${itemId}`);
  }

  updatePurchased(
    listId: number,
    itemId: number,
    purchased: boolean,
  ): Observable<ShoppingListItemDto> {
    return this.http.put<ShoppingListItemDto>(
      `${this.itemsUrl(listId)}/${itemId}/purchased`,
      { purchased },
    );
  }

  markAllPurchased(listId: number): Observable<ShoppingListItemDto[]> {
    return this.http.put<ShoppingListItemDto[]>(`${this.itemsUrl(listId)}/purchased`, null);
  }

  private itemsUrl(listId: number): string {
    return `${this.apiUrl}/${listId}/items`;
  }
}
