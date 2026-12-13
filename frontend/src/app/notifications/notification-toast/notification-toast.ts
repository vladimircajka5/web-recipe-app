import { Component, effect, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import type { NotificationData } from '../notification.model';
import { NotificationSocketService } from '../notification-socket.service';

@Component({
  selector: 'app-notification-toast',
  imports: [RouterLink],
  templateUrl: './notification-toast.html',
  styleUrl: './notification-toast.css',
})
export class NotificationToast {
  private readonly socketService = inject(NotificationSocketService);

  protected readonly notification =
    signal<NotificationData | null>(null);

  private hideTimer: ReturnType<typeof setTimeout> | null = null;

  constructor() {
    effect((onCleanup) => {
      const notification = this.socketService.latestNotification();

      this.pauseTimer();
      this.notification.set(notification);

      if (notification) {
        this.resumeTimer();
      }

      onCleanup(() => this.pauseTimer());
    });
  }

  protected dismiss(): void {
    this.pauseTimer();
    this.notification.set(null);
  }

  protected pauseTimer(): void {
    if (this.hideTimer !== null) {
      clearTimeout(this.hideTimer);
      this.hideTimer = null;
    }
  }

  protected resumeTimer(): void {
    this.pauseTimer();

    this.hideTimer = setTimeout(() => {
      this.notification.set(null);
      this.hideTimer = null;
    }, 10000);
  }
}