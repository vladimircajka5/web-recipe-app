import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  computed,
  effect,
  inject,
  input,
  signal,
  untracked,
} from '@angular/core';
import { RouterLink } from '@angular/router';

import { IngredientCategoryRequestService } from '../ingredient-category-request-service';
import { NotificationSocketService } from '../../notifications/notification-socket.service';
import { CategoryRequestStatusPipe } from '../category-request-status.pipe';

@Component({
  selector: 'app-category-request-detail',
  imports: [DatePipe, CategoryRequestStatusPipe, RouterLink],
  templateUrl: './category-request-detail.html',
  styleUrl: './category-request-detail.css',
})
export class CategoryRequestDetail {
  readonly id = input.required<string>();

  private readonly requestService = inject(IngredientCategoryRequestService);
  private readonly socketService = inject(NotificationSocketService);
  private readonly refreshQueued = signal(false);

  private readonly requestId = computed(() => {
    const value = this.id();

    if (!/^[1-9]\d*$/.test(value)) {
      return null;
    }

    const id = Number(value);

    return Number.isSafeInteger(id) ? id : null;
  });

  protected readonly request = this.requestService.loadRequest(this.requestId);

  protected readonly notFound = computed(() => {
    const error = this.request.error();

    return (
      this.requestId() === null ||
      (error instanceof HttpErrorResponse && error.status === 404)
    );
  });

  protected readonly unauthorized = computed(() => {
    const error = this.request.error();

    return error instanceof HttpErrorResponse && error.status === 401;
  });

  constructor() {
    effect(() => {
      const connectionState = this.socketService.connectionState();
      const id = this.requestId();

      if (connectionState === 'connected' && id !== null) {
        this.refreshQueued.set(true);
      }
    });

    effect(() => {
      const notification = this.socketService.latestNotification();
      const id = this.requestId();

      if (
        id !== null &&
        notification?.type === 'CATEGORY_REQUEST_DECIDED' &&
        notification.targetUrl === `/ingredient-category-requests/${id}`
      ) {
        this.refreshQueued.set(true);
      }
    });

    effect(() => {
      const queued = this.refreshQueued();
      const loading = this.request.isLoading();
      const id = this.requestId();

      if (!queued || loading || id === null) {
        return;
      }

      untracked(() => {
        this.refreshQueued.set(false);
        this.request.reload();
      });
    });
  }

  protected refresh(): void {
    this.refreshQueued.set(true);
  }
}