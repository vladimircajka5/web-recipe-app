export type NotificationType =
  | 'CATEGORY_REQUEST_SUBMITTED'
  | 'CATEGORY_REQUEST_DECIDED'
  | 'REPORT_SUBMITTED'
  | 'REPORT_DECIDED'
  | 'INGREDIENT_EXPIRING'
  | 'SHOPPING_REMINDER';

export interface NotificationData {
  id: number;
  recipientId: number;
  type: NotificationType;
  title: string;
  message: string;
  targetUrl: string;
  read: boolean;
  createdAt: string;
}

export type NotificationConnectionState =
  | 'disconnected'
  | 'connecting'
  | 'connected'
  | 'reconnecting'
  | 'error';

export interface NotificationQuery {
  page: number;
  size: number;
}