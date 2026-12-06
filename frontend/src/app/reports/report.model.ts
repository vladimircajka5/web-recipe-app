export type ReportTargetType = 'RECIPE' | 'COMMENT' | 'PHOTO';
export type ReportStatus = 'NEW' | 'WITHDRAWN';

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
}

export interface MyReportDto extends ReportDto {
  recipeId: number | null;
  targetName: string | null;
  commentAuthorUsername: string | null;
  commentText: string | null;
}