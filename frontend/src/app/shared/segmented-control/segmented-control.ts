import { Component, computed, input, output } from '@angular/core';

@Component({
  selector: 'app-segmented-control',
  templateUrl: './segmented-control.html',
  styleUrl: './segmented-control.css',
})
export class SegmentedControl<T extends string> {
  readonly label = input.required<string>();
  readonly options = input.required<readonly { value: T; label: string }[]>();
  readonly selected = input.required<T>();
  readonly selectionChange = output<T>();

  protected readonly selectedIndex = computed(() =>
    this.options().findIndex((option) => option.value === this.selected()),
  );
}
