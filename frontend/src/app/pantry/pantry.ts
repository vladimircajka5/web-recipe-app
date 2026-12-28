import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { FormField, form, maxLength, required, validate } from '@angular/forms/signals';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize, map } from 'rxjs';

import { IngredientService } from '../ingredients/ingredient.service';
import { getHttpErrorMessage } from '../shared/http-error-message';
import { SearchField } from '../shared/search-field/search-field';
import type { PantryItemDto, SavePantryItemData } from './pantry.model';
import { PantryService } from './pantry.service';

const emptyDraft = {
  ingredientId: '',
  brand: '',
  quantity: null as number | null,
  unitId: '',
  expirationDate: '',
};

@Component({
  selector: 'app-pantry',
  imports: [FormField, SearchField, RouterLink],
  templateUrl: './pantry.html',
  styleUrls: ['../shared/disclosure.css', './pantry.css'],
})
export class Pantry {
  private readonly pantryService = inject(PantryService);
  private readonly ingredientService = inject(IngredientService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly route = inject(ActivatedRoute);
  private readonly draft = signal({ ...emptyDraft });

  protected readonly inventory = this.pantryService.loadInventory();
  protected readonly fromRecipeSearch = toSignal(
    this.route.queryParamMap.pipe(map((params) => params.get('from') === 'recipe-search')),
    { initialValue: false },
  );
  protected readonly ingredients = this.ingredientService.loadIngredients(signal(true));
  protected readonly units = this.ingredientService.loadMeasurementUnits();
  protected readonly ingredientSearch = signal('');
  protected readonly saving = signal(false);
  protected readonly saveError = signal<string | null>(null);
  protected readonly editingItemId = signal<number | null>(null);
  protected readonly itemToRemove = signal<PantryItemDto | null>(null);
  protected readonly removing = signal(false);
  protected readonly removeError = signal<string | null>(null);
  protected readonly busy = computed(() => this.saving() || this.removing());

  protected readonly filteredIngredients = computed(() => {
    const search = this.ingredientSearch().trim().toLowerCase();
    const ingredients = this.ingredients.hasValue() ? this.ingredients.value() : [];

    return ingredients.filter((item) => item.name.toLowerCase().includes(search));
  });

  protected readonly selectedIngredient = computed(() => {
    const id = this.draft().ingredientId;
    return this.ingredients.hasValue()
      ? this.ingredients.value().find((item) => String(item.id) === id)
      : undefined;
  });

  protected readonly reminderItemId = toSignal(
    this.route.queryParamMap.pipe(
      map((params) => params.get('itemId')),
    ),
    { initialValue: null },
  );

  protected readonly pantryForm = form(this.draft, (path) => {
    required(path.ingredientId);
    maxLength(path.brand, 255);
    validate(path.quantity, ({ value }) => {
      const quantity = value();
      return quantity === null || quantity > 0
        ? null
        : { kind: 'quantity', message: 'Enter a quantity greater than zero.' };
    });
  });

  protected selectIngredient(id: number, picker: HTMLDetailsElement, summary: HTMLElement): void {
    this.draft.update((draft) => ({ ...draft, ingredientId: String(id) }));
    this.ingredientSearch.set('');
    this.closeIngredientPicker(picker, summary);
  }

  protected closeIngredientPicker(picker: HTMLDetailsElement, summary: HTMLElement): void {
    picker.open = false;
    summary.focus();
  }

  protected startEdit(item: PantryItemDto, heading: HTMLElement): void {
    if (this.busy()) {
      return;
    }

    this.editingItemId.set(item.id);
    this.pantryForm().reset({
      ingredientId: String(item.ingredientId),
      brand: item.brand ?? '',
      quantity: item.quantity,
      unitId: item.unitId === null ? '' : String(item.unitId),
      expirationDate: item.expirationDate ?? '',
    });
    this.ingredientSearch.set('');
    this.saveError.set(null);
    heading.focus();
  }

  protected cancelEdit(): void {
    this.editingItemId.set(null);
    this.pantryForm().reset({ ...emptyDraft });
    this.ingredientSearch.set('');
    this.saveError.set(null);
  }

  protected saveItem(event: Event): void {
    event.preventDefault();
    if (this.busy() || !this.pantryForm().valid()) {
      return;
    }

    const draft = this.draft();
    const itemId = this.editingItemId();
    const data: SavePantryItemData = {
      ingredientId: Number(draft.ingredientId),
      brand: draft.brand.trim() || null,
      quantity: draft.quantity,
      unitId: draft.unitId ? Number(draft.unitId) : null,
      expirationDate: draft.expirationDate || null,
    };
    this.saving.set(true);
    this.saveError.set(null);

    const request = itemId === null
      ? this.pantryService.addItem(data)
      : this.pantryService.updateItem(itemId, data);

    request
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: () => {
          this.cancelEdit();
          this.inventory.reload();
        },
        error: (error) => {
          this.saveError.set(getHttpErrorMessage(
            error,
            itemId === null ? 'Could not add the ingredient.' : 'Could not save the changes.',
          ));
        },
      });
  }

  protected openRemoveDialog(item: PantryItemDto, dialog: HTMLDialogElement): void {
    if (this.busy()) {
      return;
    }

    this.itemToRemove.set(item);
    this.removeError.set(null);
    dialog.showModal();
  }

  protected removeItem(dialog: HTMLDialogElement): void {
    const item = this.itemToRemove();
    if (!item || this.busy()) {
      return;
    }

    this.removing.set(true);
    this.removeError.set(null);
    this.pantryService.deleteItem(item.id)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.removing.set(false)),
      )
      .subscribe({
        next: () => {
          if (this.editingItemId() === item.id) {
            this.cancelEdit();
          }
          dialog.close();
          this.inventory.reload();
        },
        error: (error) => {
          this.removeError.set(getHttpErrorMessage(error, 'Could not remove the ingredient.'));
        },
      });
  }
}
