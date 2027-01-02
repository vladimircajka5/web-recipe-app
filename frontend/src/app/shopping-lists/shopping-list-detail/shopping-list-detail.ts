import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal, DestroyRef } from '@angular/core';
import { toSignal, takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { IngredientService } from '../../ingredients/ingredient.service';
import { getHttpErrorMessage } from '../../shared/http-error-message';
import { IngredientPicker } from '../../shared/ingredient-picker/ingredient-picker';

import type { ShoppingListDto } from '../shopping-list.model';
import { ShoppingListService } from '../shopping-list.service';

@Component({
  imports: [DatePipe, FormsModule, RouterLink, IngredientPicker],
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
  private readonly destroyRef = inject(DestroyRef);

  protected readonly list = this.shoppingListService.loadList(this.listId);
  protected readonly items = this.shoppingListService.loadItems(this.listId);
  protected readonly saving = signal(false);
  protected readonly saveError = signal('');

  protected name = '';
  protected plannedShoppingTime = '';

  protected readonly units = inject(IngredientService).loadMeasurementUnits();
  protected readonly addingItem = signal(false);
  protected readonly addItemError = signal('');

  protected ingredientId = '';
  protected quantity: number | null = null;
  protected unitId = '';

  protected canAddItem(): boolean {
    return !!this.ingredientId
      && !!this.unitId
      && this.quantity !== null
      && Number.isFinite(this.quantity)
      && this.quantity > 0
      && !this.addingItem();
  }

  protected addItem(listId: number): void {
    const quantity = this.quantity;
    if (quantity === null || !this.canAddItem()) {
      return;
    }

    this.addingItem.set(true);
    this.addItemError.set('');

    this.shoppingListService.addItem(listId, {
      ingredientId: Number(this.ingredientId),
      quantity,
      unitId: Number(this.unitId),
    }).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.addingItem.set(false)),
    ).subscribe({
      next: () => {
        this.ingredientId = '';
        this.quantity = null;
        this.unitId = '';
        this.items.reload();
      },
      error: (error) => {
        this.addItemError.set(getHttpErrorMessage(error, 'Could not add the ingredient.'));
      },
    });
  }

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
