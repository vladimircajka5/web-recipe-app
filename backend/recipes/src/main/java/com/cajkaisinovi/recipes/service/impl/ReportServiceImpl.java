package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.Comment;
import com.cajkaisinovi.recipes.domain.Recipe;
import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.ReportStatus;
import com.cajkaisinovi.recipes.domain.ReportTargetType;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.AdminReportDetailDto;
import com.cajkaisinovi.recipes.dto.AdminReportDto;
import com.cajkaisinovi.recipes.dto.MyReportDto;
import com.cajkaisinovi.recipes.exception.DuplicateReportException;
import com.cajkaisinovi.recipes.exception.ReportDecisionConflictException;
import com.cajkaisinovi.recipes.repository.CommentRepository;
import com.cajkaisinovi.recipes.repository.RecipeRepository;
import com.cajkaisinovi.recipes.repository.ReportRepository;
import com.cajkaisinovi.recipes.service.IReportService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ReportServiceImpl implements IReportService {
	
	@Autowired
    private ReportRepository reportRepository;
	
	@Autowired
    private RecipeRepository recipeRepository;
	
	@Autowired
	private CommentRepository commentRepository;

	@Override
	public Optional<Report> submitRecipeReport(long recipeId, User reporter, String reason) {
	    return submitReport(ReportTargetType.RECIPE, recipeId, reporter, reason);
	}

	@Override
	public Optional<Report> submitRecipePhotoReport(long recipeId, User reporter, String reason) {
	    return submitReport(ReportTargetType.PHOTO, recipeId, reporter, reason);
	}
	
	@Override
	public Optional<Report> submitCommentReport(long commentId, User reporter, String reason) {
	    return submitReport(ReportTargetType.COMMENT, commentId, reporter, reason);
	}

    @Override
    @Transactional
    public Optional<AdminReportDto> acceptReport(Long id, boolean removeContent) {
        return decideReport(id, ReportStatus.ACCEPTED, null).map(report -> {
            if (removeContent) {
                removeReportedContent(report);
            }
            return new AdminReportDto(report);
        });
    }
    
    @Override
    public Page<MyReportDto> findMyReports(Long reporterId, ReportStatus status, Pageable pageable) {
        Page<Report> reports;

        if (status == null) {
            reports = reportRepository.findByReporter_Id(reporterId, pageable);
        } else {
            reports = reportRepository.findByReporter_IdAndStatus(reporterId, status, pageable);
        }

        List<Long> recipeIds = reports.getContent().stream()
                .filter(this::usesRecipeId)
                .map(Report::getTargetId)
                .distinct()
                .toList();

        Map<Long, Recipe> recipesById = new HashMap<>();
        if (!recipeIds.isEmpty()) {
            for (Recipe recipe : recipeRepository.findAllById(recipeIds)) {
                recipesById.put(recipe.getId(), recipe);
            }
        }

        List<Long> commentIds = reports.getContent().stream()
                .filter(report -> report.getTargetType() == ReportTargetType.COMMENT)
                .map(Report::getTargetId)
                .distinct()
                .toList();

        Map<Long, Comment> commentsById = new HashMap<>();
        if (!commentIds.isEmpty()) {
            for (Comment comment : commentRepository.findAllByIdIn(commentIds)) {
                commentsById.put(comment.getId(), comment);
            }
        }

        return reports.map(report -> {
            Long targetId = report.getTargetId();

            if (usesRecipeId(report)) {
                Recipe recipe = recipesById.get(targetId);
                return new MyReportDto(
                        report,
                        targetId,
                        recipe == null ? null : recipe.getName(),
                        null,
                        null,
                        recipe != null && recipe.isPubliclyVisible()
                );
            }

            Comment comment = commentsById.get(targetId);
            if (comment == null) {
                return new MyReportDto(report, null, null, null, null, false);
            }

            Recipe recipe = comment.getRecipe();
            return new MyReportDto(
                    report,
                    recipe.getId(),
                    recipe.getName(),
                    comment.getAuthor().getUsername(),
                    comment.getText(),
                    recipe.isPubliclyVisible()
            );
        });
    }

    @Override
    public Page<AdminReportDto> findReportsForAdministration(ReportStatus status, Pageable pageable) {
        Page<Report> reports;

        if (status == null) {
            reports = reportRepository.findAll(pageable);
        } else {
            reports = reportRepository.findByStatus(status, pageable);
        }

        return reports.map(AdminReportDto::new);
    }

    @Override
    public Optional<AdminReportDetailDto> findReportForAdministration(Long id) {
        return reportRepository.findById(id).map(this::toAdminReportDetail);
    }

    @Override
    @Transactional
    public WithdrawalResult withdrawReport(long reportId, Long reporterId) {
        int updated = reportRepository.updateStatusForReporter(
                reportId, reporterId, ReportStatus.NEW, ReportStatus.WITHDRAWN
        );

        if (updated == 1) {
            return WithdrawalResult.WITHDRAWN;
        }

        if (reportRepository.existsByIdAndReporter_Id(reportId, reporterId)) {
            return WithdrawalResult.NOT_NEW;
        }

        return WithdrawalResult.NOT_FOUND;
    }

    @Override
    @Transactional
    public Optional<AdminReportDto> rejectReport(Long id, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A rejection reason is required.");
        }

        return decideReport(id, ReportStatus.REJECTED, reason.strip()).map(AdminReportDto::new);
    }

    private Optional<Report> decideReport(Long id, ReportStatus status, String rejectionReason) {
        int updated = reportRepository.updateStatusForDecision(
                id, ReportStatus.NEW, status, rejectionReason
        );

        if (updated == 1) {
            return reportRepository.findById(id);
        }

        if (reportRepository.existsById(id)) {
            throw new ReportDecisionConflictException(
                    "Only new reports can be accepted or rejected."
            );
        }

        return Optional.empty();
    }

    private void removeReportedContent(Report report) {
        Long targetId = report.getTargetId();
        LocalDateTime removedAt = LocalDateTime.now();

        switch (report.getTargetType()) {
            case RECIPE -> recipeRepository.removeFromPublication(targetId, removedAt);
            case PHOTO -> recipeRepository.removeMainPhoto(targetId, removedAt);
            case COMMENT -> commentRepository.deleteReportedComment(targetId);
        }
    }

    private AdminReportDetailDto toAdminReportDetail(Report report) {
        AdminReportDto reportDto = new AdminReportDto(report);
        Long targetId = report.getTargetId();

        Optional<AdminReportDetailDto> detail =
                switch (report.getTargetType()) {
                case RECIPE -> recipeRepository.findById(targetId)
                        .map(recipe -> new AdminReportDetailDto(
                                reportDto,
                                recipe.getId(),
                                recipe.getName(),
                                recipe.getAuthor().getUsername(),
                                recipe.getDescription(),
                                recipe.getMainPhotoUrl(),
                                recipe.isPubliclyVisible()
                        ));

                case PHOTO -> recipeRepository.findById(targetId)
                        .filter(recipe -> StringUtils.hasText(recipe.getMainPhotoUrl()))
                        .map(recipe -> new AdminReportDetailDto(
                                reportDto,
                                recipe.getId(),
                                recipe.getName(),
                                recipe.getAuthor().getUsername(),
                                null,
                                recipe.getMainPhotoUrl(),
                                recipe.isPubliclyVisible()
                        ));

                case COMMENT -> commentRepository.findById(targetId)
                        .map(comment -> new AdminReportDetailDto(
                                reportDto,
                                comment.getRecipe().getId(),
                                comment.getRecipe().getName(),
                                comment.getAuthor().getUsername(),
                                comment.getText(),
                                null,
                                comment.getRecipe().isPubliclyVisible()
                        ));
        };

        return detail.orElseGet(() ->
                new AdminReportDetailDto(reportDto, null, null, null, null, null, false)
        );
    }
    
    private boolean alreadyReported(Report report) {
        return reportRepository.existsByReporter_IdAndTargetTypeAndTargetId(
                report.getReporter().getId(),
                report.getTargetType(),
                report.getTargetId()
        );
    }

    private boolean targetExists(ReportTargetType targetType, long targetId) {
        return switch (targetType) {
            case RECIPE -> recipeRepository.existsByIdAndRemovedAtIsNull(targetId);
            case PHOTO -> recipeRepository.findByIdAndRemovedAtIsNull(targetId)
                    .map(Recipe::getMainPhotoUrl)
                    .filter(StringUtils::hasText)
                    .isPresent();
            case COMMENT -> commentRepository.existsByIdAndRecipe_RemovedAtIsNull(targetId);
        };
    }
    
    private boolean usesRecipeId(Report report) {
        return report.getTargetType() == ReportTargetType.RECIPE
                || report.getTargetType() == ReportTargetType.PHOTO;
    }

    private Optional<Report> submitReport(
            ReportTargetType targetType, long targetId, User reporter, String reason) {

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A report reason is required.");
        }

        if (!targetExists(targetType, targetId)) {
            return Optional.empty();
        }

        Report report = new Report(reporter, targetType, targetId, reason.strip());

        if (alreadyReported(report)) {
            throw new DuplicateReportException();
        }

        try {
            return Optional.of(reportRepository.saveAndFlush(report));
        } catch (DataIntegrityViolationException exception) {
            if (alreadyReported(report)) {
                throw new DuplicateReportException();
            }

            throw exception;
        }
    }
}