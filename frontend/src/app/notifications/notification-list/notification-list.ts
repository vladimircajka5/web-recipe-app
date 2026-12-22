import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, computed, effect, inject, input, signal, untracked,} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router, RouterLink, type UrlTree } from '@angular/router';
import { finalize } from 'rxjs';

import type {NotificationData, NotificationQuery,} from '../notification.model';
import { NotificationService } from '../notification.service';
import { NotificationSocketService } from '../notification-socket.service';

@Component({
  selector: 'app-notification-list',
  imports: [DatePipe, RouterLink],
  templateUrl: './notification-list.html',
  styleUrl: './notification-list.css',
})
export class NotificationList {
  readonly administration = input(false);

  private readonly notificationService = inject(NotificationService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly socketService = inject(NotificationSocketService);
  private readonly refreshQueued = signal(false);
  private readonly router = inject(Router);

  protected readonly pageSizes = [5, 10, 20, 50];

  protected notificationLink(targetUrl: string): UrlTree {
    return this.router.parseUrl(targetUrl);
  }
  
  protected readonly query = signal<NotificationQuery>({
    page: 0,
    size: 10,
  });

  protected readonly request =
    this.notificationService.loadPage(this.query);

  protected readonly updatingId = signal<number | null>(null);
  protected readonly actionError = signal<string | null>(null);

  protected readonly unauthorized = computed(() => {
    const error = this.request.error();

    return error instanceof HttpErrorResponse && error.status === 401;
  });

  constructor() {
    effect(() => {
      const connectionState = this.socketService.connectionState();

      // Track new notifications as well as connection changes.
      this.socketService.latestNotification();

      if (connectionState === 'connected') {
        this.refreshQueued.set(true);
      }
    });

    effect(() => {
      const queued = this.refreshQueued();
      const loading = this.request.isLoading();
      const updatingId = this.updatingId();

      if (!queued || loading || updatingId !== null) {
        return;
      }

      untracked(() => {
        this.refreshQueued.set(false);
        this.request.reload();
      });
    });
  }

  protected changeSize(value: string): void {
    const size = Number(value);

    if (
      this.updatingId() !== null ||
      this.request.isLoading() ||
      !this.pageSizes.includes(size)
    ) {
      return;
    }

    this.actionError.set(null);
    this.query.set({ page: 0, size });
  }

  protected goToPage(page: number): void {
    if (
      this.updatingId() !== null ||
      this.request.isLoading() ||
      !this.request.hasValue()
    ) {
      return;
    }

    const result = this.request.value();

    if (
      !Number.isInteger(page) ||
      page < 0 ||
      page >= result.totalPages
    ) {
      return;
    }

    this.actionError.set(null);
    this.query.update((query) => ({ ...query, page }));
  }

  protected refresh(): void {
    this.actionError.set(null);
    this.refreshQueued.set(true);
  }

  protected toggleRead(notification: NotificationData): void {
    if (
      this.updatingId() !== null ||
      this.request.isLoading()
    ) {
      return;
    }

    this.updatingId.set(notification.id);
    this.actionError.set(null);

    this.notificationService
      .updateReadStatus(notification.id, !notification.read)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.updatingId.set(null)),
      )
      .subscribe({
        next: () => {
          this.refreshQueued.set(true);
        },
        error: (error: HttpErrorResponse) => {
          if (error.status === 401) {
            this.actionError.set(
              'Sign in again to update your notifications.',
            );
          } else if (error.status === 404) {
            this.actionError.set(
              'This notification is no longer available.',
            );
            this.refreshQueued.set(true);
          } else {
            this.actionError.set(
              'Could not update the notification. Try again.',
            );
          }
        },
      });
  }
}