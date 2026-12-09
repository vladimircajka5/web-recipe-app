import type { ReportDto, ReportStatus } from '../../reports/report.model';

export interface AdminReportDto extends ReportDto {
  reporterUsername: string;
}

export interface AdminReportDetailDto {
  report: AdminReportDto;
  recipeId: number | null;
  recipeName: string | null;
  contentAuthorUsername: string | null;
  contentText: string | null;
  photoUrl: string | null;
}

export interface AdminReportQuery {
  status: ReportStatus | null;
  page: number;
  size: number;
}