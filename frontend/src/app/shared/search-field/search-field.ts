import { Component, ElementRef, input, model, viewChild } from '@angular/core';

@Component({
  selector: 'app-search-field',
  templateUrl: './search-field.html',
  styleUrl: './search-field.css',
})
export class SearchField {
  readonly inputId = input.required<string>();
  readonly label = input.required<string>();
  readonly submitOnEnter = input(true);
  readonly value = model('');

  private readonly searchInput =
    viewChild.required<ElementRef<HTMLInputElement>>('searchInput');

  focus(): void {
    this.searchInput().nativeElement.focus();
  }

  protected clear(): void {
    this.value.set('');
    this.focus();
  }

  protected handleEnter(event: Event): void {
    if (!this.submitOnEnter()) {
      event.preventDefault();
    }
  }
}
