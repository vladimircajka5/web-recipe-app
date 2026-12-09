package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.ReportStatus;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.AdminReportDetailDto;
import com.cajkaisinovi.recipes.dto.AdminReportDto;
import com.cajkaisinovi.recipes.dto.MyReportDto;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IReportService {

    Optional<Report> submitRecipeReport(long recipeId, User reporter, String reason);

    Page<MyReportDto> findMyReports(Long reporterId, ReportStatus status, Pageable pageable);
    
    WithdrawalResult withdrawReport(long reportId, Long reporterId);
    
    Optional<Report> submitRecipePhotoReport(long recipeId, User reporter, String reason);
    
    Optional<Report> submitCommentReport(long commentId, User reporter, String reason);

    Page<AdminReportDto> findReportsForAdministration(ReportStatus status, Pageable pageable);

    Optional<AdminReportDetailDto> findReportForAdministration(Long id);

    Optional<AdminReportDto> rejectReport(Long id, String reason);

    Optional<AdminReportDto> acceptReport(Long id, boolean removeContent);

    enum WithdrawalResult {
        WITHDRAWN,
        NOT_FOUND,
        NOT_NEW
    }
}