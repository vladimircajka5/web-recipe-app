import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { ShoppingListService } from './shopping-list.service';

@Component({
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './shopping-lists.html',
  styleUrl: './shopping-lists.css',
})
export class ShoppingLists {
  private readonly shoppingListService = inject(ShoppingListService);
  private readonly router = inject(Router);

  protected readonly lists = this.shoppingListService.loadLists();
  protected readonly saving = signal(false);
  protected readonly saveError = signal('');

  protected name = '';
  protected plannedShoppingTime = '';

  protected openNewList(dialog: HTMLDialogElement): void {
    this.name = '';
    this.plannedShoppingTime = '';
    this.saveError.set('');
    dialog.showModal();
  }

  protected createList(dialog: HTMLDialogElement): void {
    const name = this.name.trim();
    if (!name || this.saving()) {
      return;
    }

    this.saveError.set('');

    const plannedDate = this.plannedShoppingTime ? new Date(this.plannedShoppingTime) : null;
    if (plannedDate && Number.isNaN(plannedDate.getTime())) {
      this.saveError.set('Enter a valid shopping date and time.');
      return;
    }

    this.saving.set(true);
    this.shoppingListService.createList({
      name,
      plannedShoppingAt: plannedDate?.toISOString() ?? null,
      plannedShoppingZone: plannedDate ? Intl.DateTimeFormat().resolvedOptions().timeZone : null,
    }).subscribe({
      next: (list) => {
        this.saving.set(false);
        dialog.close();
        void this.router.navigate(['/shopping-lists', list.id]);
      },
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        const message = error.error?.message;
        this.saveError.set(
          typeof message === 'string' ? message : 'Could not create the list. Try again.',
        );
      },
    });
  }
}