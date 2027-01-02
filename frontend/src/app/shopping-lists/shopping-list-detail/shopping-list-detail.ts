import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, Injector, afterNextRender, computed, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize, type Observable } from 'rxjs';

import { IngredientService } from '../../ingredients/ingredient.service';
import { getHttpErrorMessage } from '../../shared/http-error-message';
import { IngredientPicker } from '../../shared/ingredient-picker/ingredient-picker';

import type { ShoppingListDto, ShoppingListItemDto } from '../shopping-list.model';
import { ShoppingListService } from '../shopping-list.service';

@Component({
  imports: [DatePipe, FormsModule, RouterLink, IngredientPicker],
  templateUrl: './shopping-list-detail.html',
  styleUrls: [
    '../../shared/ingredient-item.css',
    '../../shared/checkbox-options.css',
    '../shopping-lists.css',
  ],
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
  private readonly injector = inject(Injector);
  private readonly itemQuantityInput = viewChild<ElementRef<HTMLInputElement>>('itemQuantity');
  private readonly editedItem = signal<{ listId: number; itemId: number } | null>(null);
  private readonly manualArchive = signal<{ listId: number; archivedAt: string } | null>(null);

  protected readonly list = this.shoppingListService.loadList(this.listId);
  protected readonly items = this.shoppingListService.loadItems(this.listId);
  protected readonly saving = signal(false);
  protected readonly saveError = signal('');

  protected name = '';
  protected plannedShoppingTime = '';
  protected permanentlyActive = false;

  protected readonly units = inject(IngredientService).loadMeasurementUnits();
  protected readonly pendingItemAction = signal<'add' | 'edit' | 'remove' | 'purchase' | 'archive' | 'undo' | null>(null);
  protected readonly addItemError = signal('');

  protected ingredientId = '';
  protected quantity: number | null = null;
  protected unitId = '';

  protected readonly editingItemId = computed(() => {
    const item = this.editedItem();
    return item && item.listId === this.listId() ? item.itemId : null;
  });
  protected readonly updateItemError = signal('');
  protected readonly itemToRemove = signal<{ listId: number; item: ShoppingListItemDto } | null>(null);
  protected readonly removeItemError = signal('');
  protected readonly purchaseError = signal('');
  protected readonly archiveError = signal('');
  protected readonly archived = computed(() => this.list.hasValue() && this.list.value().archivedAt !== null);
  protected readonly canUndoArchive = computed(() => {
    if (!this.list.hasValue()) {
      return false;
    }

    const list = this.list.value();
    if (!list.archivedAt) {
      return false;
    }

    const manualArchive = this.manualArchive();
    return (manualArchive?.listId === list.id && manualArchive.archivedAt === list.archivedAt)
      || (this.items.hasValue() && this.items.value().some((item) => item.purchasedByAutoArchive));
  });
  protected readonly purchasedCount = computed(() =>
    this.items.hasValue() ? this.items.value().filter((item) => item.purchased).length : 0,
  );
  protected readonly itemActionsDisabled = computed(() =>
    this.archived() || this.list.isLoading() || this.saving()
    || this.editingItemId() !== null || this.pendingItemAction() !== null,
  );

  protected editQuantity: number | null = null;
  protected editUnitId = '';

  protected canAddItem(): boolean {
    return !!this.ingredientId
      && !!this.unitId
      && this.quantity !== null
      && Number.isFinite(this.quantity)
      && this.quantity > 0
      && !this.itemActionsDisabled();
  }

  protected addItem(listId: number): void {
    const quantity = this.quantity;
    if (quantity === null || !this.canAddItem()) {
      return;
    }

    this.pendingItemAction.set('add');
    this.addItemError.set('');

    this.shoppingListService.addItem(listId, {
      ingredientId: Number(this.ingredientId),
      quantity,
      unitId: Number(this.unitId),
    }).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.pendingItemAction.set(null)),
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

  protected startEditItem(listId: number, item: ShoppingListItemDto): void {
    this.editQuantity = item.quantity;
    this.editUnitId = item.unitId === null ? '' : String(item.unitId);
    this.updateItemError.set('');
    this.editedItem.set({ listId, itemId: item.id });
    afterNextRender(() => this.itemQuantityInput()?.nativeElement.focus(), {
      injector: this.injector,
    });
  }

  protected cancelEditItem(): void {
    this.editedItem.set(null);
    this.updateItemError.set('');
  }

  protected saveItemOnFocusOut(
    event: FocusEvent, editor: HTMLFormElement, listId: number, item: ShoppingListItemDto,
  ): void {
    if (event.relatedTarget instanceof Node && editor.contains(event.relatedTarget)) {
      return;
    }

    this.saveItemAmount(listId, item);
  }

  protected saveItemAmount(listId: number, item: ShoppingListItemDto): void {
    if (this.pendingItemAction() !== null || this.editingItemId() !== item.id) {
      return;
    }

    const quantity = this.editQuantity;
    const unitId = this.editUnitId ? Number(this.editUnitId) : null;
    if (quantity === item.quantity && unitId === item.unitId) {
      this.cancelEditItem();
      return;
    }

    if (quantity === null || !Number.isFinite(quantity) || quantity <= 0 || unitId === null) {
      this.updateItemError.set('Enter a quantity greater than zero and select a unit.');
      return;
    }

    this.updateItemError.set('');
    this.pendingItemAction.set('edit');
    this.shoppingListService.updateItem(listId, item.id, { quantity, unitId })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pendingItemAction.set(null)),
      )
      .subscribe({
        next: (updated) => {
          this.cancelEditItem();
          this.replaceItem(listId, updated);
        },
        error: (error) => {
          this.updateItemError.set(getHttpErrorMessage(error, 'Could not save the changes.'));
        },
      });
  }

  protected openRemoveItemDialog(listId: number, item: ShoppingListItemDto, dialog: HTMLDialogElement): void {
    this.itemToRemove.set({ listId, item });
    this.removeItemError.set('');
    dialog.showModal();
  }

  protected togglePurchased(listId: number, item: ShoppingListItemDto): void {
    this.savePurchaseChange(
      listId,
      this.shoppingListService.updatePurchased(listId, item.id, !item.purchased),
      (updated) => this.replaceItem(listId, updated),
    );
  }

  protected markAllPurchased(listId: number): void {
    this.savePurchaseChange(
      listId,
      this.shoppingListService.markAllPurchased(listId),
      (items) => this.items.set(items),
    );
  }

  protected archiveList(listId: number, dialog: HTMLDialogElement): void {
    if (this.itemActionsDisabled()) {
      return;
    }

    this.saveArchiveChange(listId, 'archive', this.shoppingListService.archiveList(listId), dialog);
  }

  protected undoArchive(list: ShoppingListDto): void {
    if (list.archivedAt && this.canUndoArchive()) {
      this.saveArchiveChange(
        list.id,
        'undo',
        this.shoppingListService.undoArchive(list.id, list.archivedAt),
      );
    }
  }

  protected removeItem(dialog: HTMLDialogElement): void {
    const selection = this.itemToRemove();
    if (!selection || selection.listId !== this.listId() || this.itemActionsDisabled()) {
      return;
    }

    const { listId, item } = selection;
    this.pendingItemAction.set('remove');
    this.removeItemError.set('');
    this.shoppingListService.deleteItem(listId, item.id)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pendingItemAction.set(null)),
      )
      .subscribe({
        next: () => {
          dialog.close();
          if (listId === this.listId() && this.items.hasValue()) {
            this.items.set(this.items.value().filter((entry) => entry.id !== item.id));
          }
        },
        error: (error) => {
          this.removeItemError.set(getHttpErrorMessage(error, 'Could not remove the ingredient.'));
        },
      });
  }

  protected openEditList(dialog: HTMLDialogElement, list: ShoppingListDto): void {
    this.name = list.name;
    this.plannedShoppingTime = this.toLocalInputValue(list.plannedShoppingAt);
    this.permanentlyActive = list.permanentlyActive;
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
      permanentlyActive: this.permanentlyActive,
    }).subscribe({
      next: (updated) => {
        this.saving.set(false);
        dialog.close();
        if (list.id === this.listId()) {
          this.list.set(updated);
        }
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

  private savePurchaseChange<T>(
    listId: number,
    request: Observable<T>,
    apply: (result: T) => void,
  ): void {
    if (listId !== this.listId() || this.itemActionsDisabled()) {
      return;
    }

    this.pendingItemAction.set('purchase');
    this.purchaseError.set('');

    request.pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.pendingItemAction.set(null)),
    ).subscribe({
      next: (result) => {
        if (listId === this.listId()) {
          apply(result);
          this.list.reload();
        }
      },
      error: (error) => {
        if (listId === this.listId()) {
          this.purchaseError.set(getHttpErrorMessage(error, 'Could not update purchase status.'));
          if (error.status === 409) {
            this.list.reload();
            this.items.reload();
          }
        }
      },
    });
  }

  private saveArchiveChange(
    listId: number,
    action: 'archive' | 'undo',
    request: Observable<ShoppingListDto>,
    dialog?: HTMLDialogElement,
  ): void {
    if (listId !== this.listId() || this.pendingItemAction() !== null) {
      return;
    }

    this.pendingItemAction.set(action);
    this.archiveError.set('');
    request.pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.pendingItemAction.set(null)),
    ).subscribe({
      next: (updated) => {
        dialog?.close();
        if (listId === this.listId()) {
          this.manualArchive.set(action === 'archive' && updated.archivedAt
            ? { listId, archivedAt: updated.archivedAt }
            : null);
          this.list.set(updated);
          this.items.reload();
        }
      },
      error: (error) => {
        if (listId === this.listId()) {
          const fallback = action === 'archive' ? 'Could not archive the list.' : 'Could not undo archiving.';
          this.archiveError.set(getHttpErrorMessage(error, fallback));
          if (error.status === 409) {
            this.list.reload();
            this.items.reload();
          }
        }
      },
    });
  }

  private replaceItem(listId: number, updated: ShoppingListItemDto): void {
    if (listId === this.listId() && this.items.hasValue()) {
      this.items.set(this.items.value().map((item) => item.id === updated.id ? updated : item));
    }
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
