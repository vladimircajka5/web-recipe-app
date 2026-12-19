import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormField, form, maxLength, required, validate } from '@angular/forms/signals';
import { finalize } from 'rxjs';

import { IngredientService } from '../ingredients/ingredient.service';
import { getHttpErrorMessage } from '../shared/http-error-message';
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
  imports: [FormField],
  templateUrl: './pantry.html',
  styleUrls: ['../shared/disclosure.css', './pantry.css'],
})
export class Pantry {
  private readonly pantryService = inject(PantryService);
  private readonly ingredientService = inject(IngredientService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly draft = signal({ ...emptyDraft });

  protected readonly inventory = this.pantryService.loadInventory();
  protected readonly ingredients = this.ingredientService.loadIngredients(signal(true));
  protected readonly units = this.ingredientService.loadMeasurementUnits();
  protected readonly ingredientSearch = signal('');
  protected readonly saving = signal(false);
  protected readonly saveError = signal<string | null>(null);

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

  protected addItem(event: Event): void {
    event.preventDefault();
    if (this.saving() || !this.pantryForm().valid()) {
      return;
    }

    const draft = this.draft();
    this.saving.set(true);
    this.saveError.set(null);

    this.pantryService
      .addItem({
        ingredientId: Number(draft.ingredientId),
        brand: draft.brand.trim() || null,
        quantity: draft.quantity,
        unitId: draft.unitId ? Number(draft.unitId) : null,
        expirationDate: draft.expirationDate || null,
      })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: () => {
          this.pantryForm().reset({ ...emptyDraft });
          this.ingredientSearch.set('');
          this.inventory.reload();
        },
        error: (error) => {
          this.saveError.set(getHttpErrorMessage(error, 'Could not add the ingredient.'));
        },
      });
  }
}
