import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';

import type { ShoppingListDto } from '../shopping-list.model';
import { ShoppingListService } from '../shopping-list.service';

@Component({
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './shopping-list-detail.html',
  styleUrl: '../shopping-lists.css',
})
export class ShoppingListDetail {
  private readonly shoppingListService = inject(ShoppingListService);
  private readonly route = inject(ActivatedRoute);
  private readonly params = toSignal(this.route.paramMap, {
    initialValue: this.route.snapshot.paramMap,
  });

  private readonly listId = computed(() => {
    const id = Number(this.params().get('id'));
    return Number.isSafeInteger(id) && id > 0 ? id : undefined;
  });

  protected readonly list = this.shoppingListService.loadList(this.listId);
  protected readonly saving = signal(false);
  protected readonly saveError = signal('');

  protected name = '';
  protected plannedShoppingTime = '';

  protected openEditList(dialog: HTMLDialogElement, list: ShoppingListDto): void {
    this.name = list.name;
    this.plannedShoppingTime = this.toLocalInputValue(list.plannedShoppingAt);
    this.saveError.set('');
    dialog.showModal();
  }

  protected saveList(dialog: HTMLDialogElement, list: ShoppingListDto): void {
    const name = this.name.trim();
    if (!name || this.saving()) {
      return;
    }

    this.saveError.set('');

    let { plannedShoppingAt, plannedShoppingZone } = list;
    if (this.plannedShoppingTime !== this.toLocalInputValue(plannedShoppingAt)) {
      const date = this.plannedShoppingTime ? new Date(this.plannedShoppingTime) : null;

      if (date && (
        Number.isNaN(date.getTime()) ||
        this.toLocalInputValue(date.toISOString()) !== this.plannedShoppingTime
      )) {
        this.saveError.set('Enter a valid shopping date and time.');
        return;
      }

      plannedShoppingAt = date?.toISOString() ?? null;
      plannedShoppingZone = date ? Intl.DateTimeFormat().resolvedOptions().timeZone : null;
    }

    this.saving.set(true);
    this.shoppingListService.updateList(list.id, {
      name,
      plannedShoppingAt,
      plannedShoppingZone,
    }).subscribe({
      next: () => {
        this.saving.set(false);
        dialog.close();
        this.list.reload();
      },
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        const message = error.error?.message;
        this.saveError.set(
          typeof message === 'string' ? message : 'Could not save the list. Try again.',
        );
      },
    });
  }

  private toLocalInputValue(instant: string | null): string {
    if (!instant) {
      return '';
    }

    const date = new Date(instant);
    const localTime = date.getTime() - date.getTimezoneOffset() * 60_000;
    return new Date(localTime).toISOString().slice(0, 16);
  }
}
