import { NgModule } from '@angular/core';
import { RouterModule, type Routes } from '@angular/router';

import { authGuard } from '../auth/auth.guard';
import { NotificationList } from './notification-list/notification-list';

const routes: Routes = [
  {
    path: '',
    component: NotificationList,
    canActivate: [authGuard],
    data: { administration: false },
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
})
export class NotificationsModule {}