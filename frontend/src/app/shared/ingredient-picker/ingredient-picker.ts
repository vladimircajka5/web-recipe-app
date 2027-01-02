import { Component, computed, inject, input, model, signal } from '@angular/core';

import { IngredientService } from '../../ingredients/ingredient.service';
import { SearchField } from '../search-field/search-field';

@Component({
  selector: 'app-ingredient-picker',
  imports: [SearchField],
  templateUrl: './ingredient-picker.html',
  styleUrls: ['../disclosure.css', './ingredient-picker.css'],
})
export class IngredientPicker {
  readonly inputId = input.required<string>();
  readonly disabled = input(false);
  readonly required = input(false);
  readonly ingredientId = model('');

  protected readonly ingredients = inject(IngredientService).loadIngredients(signal(true));
  protected readonly search = signal('');

  private readonly catalog = computed(() =>
    this.ingredients.hasValue() ? this.ingredients.value() : [],
  );

  protected readonly selectedName = computed(() =>
    this.catalog().find((ingredient) => String(ingredient.id) === this.ingredientId())?.name,
  );

  protected readonly filteredIngredients = computed(() => {
    const query = this.search().trim().toLowerCase();
    return this.catalog().filter((ingredient) => ingredient.name.toLowerCase().includes(query));
  });

  clearSearch(): void {
    this.search.set('');
  }

  protected selectIngredient(id: number, picker: HTMLDetailsElement, summary: HTMLElement): void {
    this.ingredientId.set(String(id));
    this.clearSearch();
    this.closePicker(picker, summary);
  }

  protected closePicker(picker: HTMLDetailsElement, summary: HTMLElement): void {
    picker.open = false;
    summary.focus();
  }
}
