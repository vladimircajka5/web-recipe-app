import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';

import { AuthService } from './auth/auth.service';
import { NotificationSocketService } from './notifications/notification-socket.service';
import { NotificationToast } from './notifications/notification-toast/notification-toast';

@Component({
  imports: [RouterLink, RouterOutlet, NotificationToast],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly notificationSocketService = inject(NotificationSocketService);

  protected readonly currentUser = this.authService.currentUser;

  protected logout(): void {
    this.authService.logout();
    this.router.navigate(['/']);
  }


  protected openPendingFeature(): void {
    if (this.currentUser() === null) {
      this.router.navigate(['/login']);
    }
  }
}