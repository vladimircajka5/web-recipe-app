package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.domain.report.Report;
import com.cajkaisinovi.recipes.domain.report.ReportStatus;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.report.AdminReportDetailDto;
import com.cajkaisinovi.recipes.dto.report.AdminReportDto;
import com.cajkaisinovi.recipes.dto.report.MyReportDto;

import java.util.Optional;
import java.util.UUID;

import com.cajkaisinovi.recipes.dto.PageResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IReportService {

    Optional<Report> submitRecipeReport(long recipeId, User reporter, String reason);

    PageResponseDto<MyReportDto> findMyReports(Long reporterId, ReportStatus status, Pageable pageable);
    
    WithdrawalResult withdrawReport(long reportId, Long reporterId);
    
    Optional<Report> submitRecipePhotoReport(long recipeId, User reporter, String reason);
    
    Optional<Report> submitCommentReport(long commentId, User reporter, String reason);

    Page<AdminReportDto> findReportsForAdministration(ReportStatus status, Pageable pageable);

    Optional<AdminReportDetailDto> findReportForAdministration(Long id);

    Optional<AdminReportDto> rejectReport(Long id, String reason);

    Optional<AdminReportDto> acceptReport(Long id, boolean removeContent);

    Optional<MyReportDto> findMyReport(Long reportId, Long reporterId);

    Optional<Report> submitAdditionalRecipePhotoReport(long recipeId, UUID photoId, User reporter, String reason);

    enum WithdrawalResult {
        WITHDRAWN,
        NOT_FOUND,
        NOT_NEW
    }
}