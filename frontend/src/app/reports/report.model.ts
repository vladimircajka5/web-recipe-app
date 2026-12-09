export type ReportTargetType = 'RECIPE' | 'COMMENT' | 'PHOTO';
export type ReportStatus = 'NEW' | 'ACCEPTED' | 'REJECTED' | 'WITHDRAWN';

export interface CreateReportData {
  reason: string;
}

export interface ReportDto {
  id: number;
  targetType: ReportTargetType;
  targetId: number;
  reason: string;
  status: ReportStatus;
  createdAt: string;
  rejectionReason: string | null;
}

export interface MyReportDto extends ReportDto {
  recipeId: number | null;
  targetName: string | null;
  commentAuthorUsername: string | null;
  commentText: string | null;
  recipeVisible: boolean;
}

export interface MyReportsQuery {
  page: number;
  status: ReportStatus | null;
}