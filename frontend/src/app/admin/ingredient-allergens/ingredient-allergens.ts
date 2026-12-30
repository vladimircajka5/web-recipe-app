import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  DestroyRef,
  computed,
  effect,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import type { AllergenOption } from '../../ingredients/ingredient.model';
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

  // ===== Dependencies =====

  private readonly ingredientService = inject(IngredientService);
  private readonly destroyRef = inject(DestroyRef);


  // ===== Component state =====

  private readonly catalogEnabled = signal(true);
  private readonly savedIds = signal<number[]>([]);

  protected readonly selectedIngredientId = signal<number | null>(null);
  protected readonly selectedIds = signal<number[]>([]);

  protected readonly pending = signal(false);
  protected readonly message = signal<string | null>(null);
  protected readonly saveError = signal<string | null>(null);


  // ===== Data retrieval =====

  protected readonly ingredientsRequest =
    this.ingredientService.loadIngredients(this.catalogEnabled);

  protected readonly allergensRequest =
    this.ingredientService.loadAllergens();

  protected readonly associationsRequest =
    this.ingredientService.loadIngredientAllergens(
      this.selectedIngredientId,
    );


  // ===== Computed data =====

  protected readonly ingredients = computed(() =>
    this.ingredientsRequest.hasValue()
      ? this.ingredientsRequest.value()
      : [],
  );

  protected readonly allergens = computed(() => {
    if (!this.allergensRequest.hasValue()) {
      return [];
    }

    return [...this.allergensRequest.value()].sort(
      (left, right) =>
        left.name.localeCompare(right.name) || left.id - right.id,
    );
  });

  protected readonly selectedIngredient = computed(() =>
    this.ingredients().find(
      (item) => item.id === this.selectedIngredientId(),
    ) ?? null,
  );


  // ===== Editor state =====

  protected readonly loading = computed(() =>
    this.allergensRequest.isLoading() ||
    this.associationsRequest.isLoading(),
  );

  protected readonly loadError = computed(() =>
    Boolean(
      this.allergensRequest.error() ||
      this.associationsRequest.error(),
    ),
  );

  protected readonly ready = computed(() =>
    this.selectedIngredient() !== null &&
    this.allergensRequest.hasValue() &&
    this.associationsRequest.hasValue() &&
    !this.loading() &&
    !this.loadError(),
  );

  protected readonly hasChanges = computed(() => {
    const selected = this.selectedIds();
    const saved = this.savedIds();

    return selected.length !== saved.length ||
      selected.some((id) => !saved.includes(id));
  });

  protected readonly canSave = computed(() =>
    this.ready() && !this.pending() && this.hasChanges(),
  );


  // ===== Association synchronization =====

  constructor() {
    effect(() => {
      if (
        this.associationsRequest.isLoading() ||
        !this.associationsRequest.hasValue()
      ) {
        return;
      }

      this.setAssociations(this.associationsRequest.value());
    });
  }


  // ===== Ingredient selection =====

  protected changeIngredient(value: string): void {
    if (this.pending() || this.hasChanges()) {
      return;
    }

    const id = value === '' ? null : Number(value);

    if (id !== null && !this.ingredients().some((item) => item.id === id)) {
      return;
    }

    this.setAssociations([]);
    this.clearMessages();
    this.selectedIngredientId.set(id);
  }


  // ===== Allergen selection =====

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
    this.clearMessages();
  }

  protected cancelChanges(): void {
    if (this.pending()) {
      return;
    }

    this.selectedIds.set([...this.savedIds()]);
    this.clearMessages();
  }

  protected reloadEditor(): void {
    if (this.pending()) {
      return;
    }

    this.clearMessages();
    this.allergensRequest.reload();
    this.associationsRequest.reload();
  }


  // ===== Association management =====

  protected save(event: Event): void {
    event.preventDefault();

    const id = this.selectedIngredientId();

    if (id === null || !this.canSave()) {
      return;
    }

    this.pending.set(true);
    this.clearMessages();

    this.ingredientService
      .updateIngredientAllergens(id, {
        allergenIds: [...this.selectedIds()],
      })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pending.set(false)),
      )
      .subscribe({
        next: (allergens) => {
          this.setAssociations(allergens);
          this.message.set('Allergen associations were saved.');
        },
        error: (error: HttpErrorResponse) => {
          this.saveError.set(
            typeof error.error?.message === 'string'
              ? error.error.message
              : 'Could not save allergen associations.',
          );
        },
      });
  }


  // ===== Editor helpers =====

  private setAssociations(allergens: AllergenOption[]): void {
    const ids = allergens.map((allergen) => allergen.id);

    this.selectedIds.set(ids);
    this.savedIds.set([...ids]);
  }

  private clearMessages(): void {
    this.message.set(null);
    this.saveError.set(null);
  }
}