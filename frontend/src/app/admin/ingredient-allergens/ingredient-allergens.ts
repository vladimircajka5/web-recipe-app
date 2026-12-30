import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, computed, effect, inject, signal, } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { IngredientService } from '../../ingredients/ingredient.service';

@Component({
  selector: 'app-ingredient-allergens',
  imports: [RouterLink],
  templateUrl: './ingredient-allergens.html',
  styleUrls: [
    '../admin-management.css',
    './ingredient-allergens.css',
  ],
})
export class IngredientAllergens {
  private readonly ingredientService = inject(IngredientService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly catalogEnabled = signal(true);
  private readonly savedIds = signal<number[]>([]);

  protected readonly selectedIngredientId = signal<number | null>(null);
  protected readonly selectedIds = signal<number[]>([]);
  protected readonly pending = signal(false);
  protected readonly message = signal<string | null>(null);
  protected readonly saveError = signal<string | null>(null);

  protected readonly ingredientsRequest =
    this.ingredientService.loadIngredients(this.catalogEnabled);

  protected readonly allergensRequest =
    this.ingredientService.loadAllergens();

  protected readonly associationsRequest =
    this.ingredientService.loadIngredientAllergens(
      this.selectedIngredientId
    );

  protected readonly ingredients = computed(() =>
    this.ingredientsRequest.hasValue()
      ? this.ingredientsRequest.value()
      : []
  );

  protected readonly allergens = computed(() => {
    if (!this.allergensRequest.hasValue()) {
      return [];
    }

    return [...this.allergensRequest.value()].sort(
      (left, right) =>
        left.name.localeCompare(right.name) || left.id - right.id
    );
  });

  protected readonly selectedIngredient = computed(() =>
    this.ingredients().find(
      (item) => item.id === this.selectedIngredientId()
    ) ?? null
  );

  protected readonly ready = computed(() =>
    this.selectedIngredient() !== null &&
    this.allergensRequest.hasValue() &&
    !this.allergensRequest.isLoading() &&
    !this.allergensRequest.error() &&
    this.associationsRequest.hasValue() &&
    !this.associationsRequest.isLoading() &&
    !this.associationsRequest.error()
  );

  protected readonly hasChanges = computed(() => {
    const selected = this.selectedIds();
    const saved = this.savedIds();

    return selected.length !== saved.length ||
      selected.some((id) => !saved.includes(id));
  });

  constructor() {
    effect(() => {
      if (
        this.associationsRequest.isLoading() ||
        !this.associationsRequest.hasValue()
      ) {
        return;
      }

      const ids = this.associationsRequest.value().map(
        (allergen) => allergen.id
      );

      this.selectedIds.set(ids);
      this.savedIds.set([...ids]);
    });
  }

  protected changeIngredient(value: string): void {
    if (this.pending() || this.hasChanges()) {
      return;
    }

    const id = value === '' ? null : Number(value);

    if (
      id !== null &&
      !this.ingredients().some((item) => item.id === id)
    ) {
      return;
    }

    this.selectedIds.set([]);
    this.savedIds.set([]);
    this.message.set(null);
    this.saveError.set(null);
    this.selectedIngredientId.set(id);
  }

  protected toggleAllergen(id: number, checked: boolean): void {
    if (this.pending() || !this.ready()) {
      return;
    }

    const ids = new Set(this.selectedIds());

    if (checked) {
      ids.add(id);
    } else {
      ids.delete(id);
    }

    this.selectedIds.set([...ids]);
    this.message.set(null);
    this.saveError.set(null);
  }

  protected cancelChanges(): void {
    if (this.pending()) {
      return;
    }

    this.selectedIds.set([...this.savedIds()]);
    this.message.set(null);
    this.saveError.set(null);
  }

  protected reloadEditor(): void {
    if (this.pending()) {
      return;
    }

    this.saveError.set(null);
    this.allergensRequest.reload();
    this.associationsRequest.reload();
  }

  protected save(event: Event): void {
    event.preventDefault();

    const id = this.selectedIngredientId();

    if (
      id === null ||
      this.pending() ||
      !this.ready() ||
      !this.hasChanges()
    ) {
      return;
    }

    this.pending.set(true);
    this.message.set(null);
    this.saveError.set(null);

    this.ingredientService.updateIngredientAllergens(id, {
      allergenIds: [...this.selectedIds()],
    })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pending.set(false))
      )
      .subscribe({
        next: (allergens) => {
          const ids = allergens.map((allergen) => allergen.id);

          this.selectedIds.set(ids);
          this.savedIds.set([...ids]);
          this.message.set('Allergen associations were saved.');
        },
        error: (error: HttpErrorResponse) => {
          this.saveError.set(
            typeof error.error?.message === 'string'
              ? error.error.message
              : 'Could not save allergen associations.'
          );
        },
      });
  }
}