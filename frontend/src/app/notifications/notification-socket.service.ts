import { Injectable, effect, inject, signal } from '@angular/core';
import { Client } from '@stomp/stompjs';

import { environment } from '../../env/environment';
import { AuthService } from '../auth/auth.service';
import type { NotificationConnectionState, NotificationData, } from './notification.model';

@Injectable({ providedIn: 'root' })
export class NotificationSocketService {
  private readonly authService = inject(AuthService);

  private readonly connectionStateValue =
    signal<NotificationConnectionState>('disconnected');

  private readonly connectionErrorValue = signal<string | null>(null);

  private readonly latestNotificationValue =
    signal<NotificationData | null>(null);

  readonly connectionState = this.connectionStateValue.asReadonly();
  readonly connectionError = this.connectionErrorValue.asReadonly();
  readonly latestNotification = this.latestNotificationValue.asReadonly();

  constructor() {
    effect((onCleanup) => {
      const user = this.authService.currentUser();
      const token = this.authService.getToken();

      if (!user || !token) {
        return;
      }

      const expiresAt = this.tokenExpiration(token);

      if (expiresAt === null || expiresAt <= Date.now()) {
        this.connectionStateValue.set('error');
        this.connectionErrorValue.set(
          'Sign in again to receive notifications.',
        );
        return;
      }

      let stopped = false;

      const isCurrentConnection = (): boolean =>
        !stopped &&
        this.authService.currentUser()?.id === user.id &&
        this.authService.getToken() === token;

      const stop = (): void => {
        stopped = true;
        void client.deactivate();
      };

      const expire = (): void => {
        if (!isCurrentConnection()) {
          return;
        }

        stop();
        this.connectionStateValue.set('error');
        this.connectionErrorValue.set(
          'Your session has expired. Sign in again to receive notifications.',
        );
      };

      const client = new Client({
        brokerURL:
          `${environment.apiHost.replace(/^http/, 'ws').replace(/\/$/, '')}` +
          '/ws/notifications',

        reconnectDelay: 5000,
        connectionTimeout: 8000,
        heartbeatIncoming: 10000,
        heartbeatOutgoing: 10000,

        // Keep tokens and message contents out of debug logs.
        debug: () => {},
      });

      client.beforeConnect = () => {
        if (!isCurrentConnection()) {
          stop();
          return;
        }

        if (Date.now() >= expiresAt) {
          expire();
          return;
        }

        client.connectHeaders = {
          Authorization: `Bearer ${token}`,
        };

        this.connectionStateValue.set('connecting');
      };

      client.onConnect = () => {
        if (!isCurrentConnection()) {
          stop();
          return;
        }

        this.connectionStateValue.set('connected');
        this.connectionErrorValue.set(null);

        client.subscribe('/user/queue/notifications', (frame) => {
          if (!isCurrentConnection()) {
            return;
          }

          try {
            const notification = JSON.parse(
              frame.body,
            ) as NotificationData;

            if (
              !notification ||
              !Number.isSafeInteger(notification.id) ||
              notification.id <= 0 ||
              notification.recipientId !== user.id ||
              typeof notification.title !== 'string' ||
              typeof notification.message !== 'string' ||
              typeof notification.targetUrl !== 'string'
            ) {
              throw new Error('Invalid notification.');
            }

            if (
              this.latestNotificationValue()?.id === notification.id
            ) {
              return;
            }

            this.latestNotificationValue.set(notification);
          } catch {
            this.connectionErrorValue.set(
              'A notification could not be read.',
            );
          }
        });
      };

      client.onWebSocketClose = () => {
        if (!isCurrentConnection()) {
          return;
        }

        this.connectionStateValue.set('reconnecting');
        this.connectionErrorValue.set(
          'Notification connection was lost. Reconnecting...',
        );
      };

      client.onStompError = () => {
        if (!isCurrentConnection()) {
          return;
        }

        stop();
        this.connectionStateValue.set('error');
        this.connectionErrorValue.set(
          'Notification connection was rejected. Sign in again or try later.',
        );
      };

      const expiryTimer = setTimeout(
        expire,
        expiresAt - Date.now(),
      );

      onCleanup(() => {
        clearTimeout(expiryTimer);
        stop();

        this.connectionStateValue.set('disconnected');
        this.connectionErrorValue.set(null);
        this.latestNotificationValue.set(null);
      });

      client.activate();
    });
  }

  private tokenExpiration(token: string): number | null {
    try {
      const encodedPayload = token.split('.')[1];

      if (!encodedPayload) {
        return null;
      }

      const base64 = encodedPayload
        .replace(/-/g, '+')
        .replace(/_/g, '/');

      const padded = base64.padEnd(
        Math.ceil(base64.length / 4) * 4,
        '=',
      );

      const payload = JSON.parse(atob(padded)) as {
        exp?: unknown;
      };

      return typeof payload.exp === 'number' &&
        Number.isFinite(payload.exp)
        ? payload.exp * 1000
        : null;
    } catch {
      return null;
    }
  }
}