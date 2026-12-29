package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.domain.report.Report;
import com.cajkaisinovi.recipes.domain.report.ReportStatus;
import com.cajkaisinovi.recipes.domain.report.ReportTargetType;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.*;
import com.cajkaisinovi.recipes.dto.report.*;
import com.cajkaisinovi.recipes.exception.DuplicateReportException;
import com.cajkaisinovi.recipes.exception.ReportDecisionConflictException;
import com.cajkaisinovi.recipes.repository.CommentRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.repository.ReportRepository;
import com.cajkaisinovi.recipes.service.notification.INotificationService;
import com.cajkaisinovi.recipes.service.IReportService;
import com.cajkaisinovi.recipes.service.recipe.IRecipeMediaService;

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
import java.util.UUID;

@Service
public class ReportServiceImpl implements IReportService {
	
	@Autowired
    private ReportRepository reportRepository;
	
	@Autowired
    private RecipeRepository recipeRepository;
	
	@Autowired
	private CommentRepository commentRepository;

    @Autowired
    private INotificationService notificationService;

    @Autowired
    private IRecipeMediaService recipeMediaService;

	@Override
	public Optional<Report> submitRecipeReport(long recipeId, User reporter, String reason) {
	    return submitReport(ReportTargetType.RECIPE, recipeId, reporter, reason);
	}

	@Override
	public Optional<Report> submitRecipePhotoReport(long recipeId, User reporter, String reason) {
	    return submitReport(ReportTargetType.PHOTO, recipeId, reporter, reason);
	}

    @Override
    public Optional<Report> submitAdditionalRecipePhotoReport(long recipeId, UUID photoId, User reporter, String reason) {
        return submitReport(ReportTargetType.PHOTO, recipeId, reporter, reason, photoId.toString());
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
    public PageResponseDto<MyReportDto> findMyReports(
            Long reporterId, ReportStatus status, Pageable pageable) {
        Page<Report> reports;

        if (status == null) {
            reports = reportRepository.findByReporter_Id(reporterId, pageable);
        } else {
            reports = reportRepository.findByReporter_IdAndStatus(reporterId, status, pageable);
        }

        Map<Long, ReportedRecipeDetails> recipesById = findReportedRecipes(reports.getContent());
        Map<Long, ReportedCommentDetails> commentsById = findReportedComments(reports.getContent());

        Page<MyReportDto> myReportDto = reports.map(
                report -> toMyReportDto(report, recipesById, commentsById, null)
        );

        return new PageResponseDto<>(myReportDto);
    }

    @Override
    public Optional<MyReportDto> findMyReport(Long reportId, Long reporterId) {
        return reportRepository.findByIdAndReporter_Id(reportId, reporterId)
                .map(report -> {
                    Boolean photoAvailable = null;
                    if (report.getTargetType() == ReportTargetType.PHOTO && !report.getPhotoKey().isEmpty()) {
                        photoAvailable = recipeMediaService
                                .findGalleryPhotoUrl(report.getTargetId(), report.getPhotoKey())
                                .isPresent();
                    }

                    List<Report> reports = List.of(report);
                    return toMyReportDto(
                            report,
                            findReportedRecipes(reports),
                            findReportedComments(reports),
                            photoAvailable
                    );
                });
    }

    private Map<Long, ReportedRecipeDetails> findReportedRecipes(List<Report> reports) {
        List<Long> recipeIds = reports.stream()
                .filter(this::usesRecipeId)
                .map(Report::getTargetId)
                .distinct()
                .toList();

        Map<Long, ReportedRecipeDetails> recipesById = new HashMap<>();
        if (!recipeIds.isEmpty()) {
            for (ReportedRecipeDetails recipe : recipeRepository.findReportDetailsByIds(recipeIds)) {
                recipesById.put(recipe.getId(), recipe);
            }
        }

        return recipesById;
    }

    private Map<Long, ReportedCommentDetails> findReportedComments(List<Report> reports) {
        List<Long> commentIds = reports.stream()
                .filter(report -> report.getTargetType() == ReportTargetType.COMMENT)
                .map(Report::getTargetId)
                .distinct()
                .toList();

        Map<Long, ReportedCommentDetails> commentsById = new HashMap<>();
        if (!commentIds.isEmpty()) {
            for (ReportedCommentDetails comment : commentRepository.findReportDetailsByIds(commentIds)) {
                commentsById.put(comment.getId(), comment);
            }
        }

        return commentsById;
    }

    private MyReportDto toMyReportDto(
            Report report,
            Map<Long, ReportedRecipeDetails> recipesById,
            Map<Long, ReportedCommentDetails> commentsById,
            Boolean photoAvailable
    ) {
        Long targetId = report.getTargetId();

        if (usesRecipeId(report)) {
            ReportedRecipeDetails recipe = recipesById.get(targetId);

            return new MyReportDto(
                    report,
                    targetId,
                    recipe == null ? null : recipe.getName(),
                    null,
                    null,
                    recipe != null && recipe.isPubliclyVisible(),
                    photoAvailable
            );
        }

        ReportedCommentDetails comment = commentsById.get(targetId);
        if (comment == null) {
            return new MyReportDto(report, null, null, null, null, false, null);
        }

        return new MyReportDto(
                report,
                comment.getRecipeId(),
                comment.getRecipeName(),
                comment.getAuthorUsername(),
                comment.getText(),
                comment.isRecipeVisible(),
                null
        );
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
            return reportRepository.findById(id).map(report -> {
                notifyReporterOfDecision(report, status);
                return report;
            });
        }

        if (reportRepository.existsById(id)) {
            throw new ReportDecisionConflictException(
                    "Only new reports can be accepted or rejected."
            );
        }

        return Optional.empty();
    }

    private void notifyReporterOfDecision(Report report, ReportStatus status) {
        Long reportId = report.getId();
        Long reporterId = report.getReporter().getId();
        boolean accepted = status == ReportStatus.ACCEPTED;

        String title = accepted ? "Report accepted" : "Report rejected";
        String message = "Your report #" + reportId
                + (accepted ? " was accepted." : " was rejected.");
        String targetUrl = "/users/" + reporterId + "/reports?reportId=" + reportId;
        String eventKey = "report:" + reportId + ":decision";

        notificationService.createNotificationInCurrentTransaction(
                reporterId,
                NotificationType.REPORT_DECIDED,
                title,
                message,
                targetUrl,
                eventKey
        );
    }

    private void removeReportedContent(Report report) {
        Long targetId = report.getTargetId();

        switch (report.getTargetType()) {
            case RECIPE -> recipeRepository.findById(targetId)
                    .ifPresent(recipeRepository::delete);
            case PHOTO -> {
                if (report.getPhotoKey().isEmpty()) {
                    recipeRepository.removeMainPhoto(targetId, LocalDateTime.now());
                } else {
                    recipeMediaService.removeGalleryPhoto(targetId, report.getPhotoKey());
                }
            }
            case COMMENT -> commentRepository.deleteReportedComment(targetId);
        }
    }

    private AdminReportDetailDto toAdminReportDetail(Report report) {
        AdminReportDto reportDto = new AdminReportDto(report);

        Optional<AdminReportDetailDto> detail = switch (report.getTargetType()) {
            case RECIPE, PHOTO -> findAdminRecipeOrPhotoDetail(reportDto);
            case COMMENT -> findAdminCommentDetail(reportDto);
        };

        return detail.orElseGet(() ->
                new AdminReportDetailDto(reportDto, null, null, null, null, null, false)
        );
    }

    private Optional<AdminReportDetailDto> findAdminRecipeOrPhotoDetail(AdminReportDto report) {
        Long recipeId = report.getTargetId();
        ReportedRecipeDetails recipe = recipeRepository.findReportDetailsByIds(List.of(recipeId))
                .stream()
                .findFirst()
                .orElse(null);

        if (recipe == null) {
            return Optional.empty();
        }

        boolean photoReport = report.getTargetType() == ReportTargetType.PHOTO;
        String photoKey = report.getPhotoKey();
        String photoUrl = recipe.getMainPhotoUrl();

        if (photoReport && !photoKey.isEmpty()) {
            photoUrl = recipeMediaService.findGalleryPhotoUrl(recipeId, photoKey).orElse(null);
        } else if (photoReport && !StringUtils.hasText(photoUrl)) {
            return Optional.empty();
        }

        return Optional.of(new AdminReportDetailDto(
                report,
                recipe.getId(),
                recipe.getName(),
                recipe.getAuthorUsername(),
                photoReport ? null : recipe.getDescription(),
                photoUrl,
                recipe.isPubliclyVisible()
        ));
    }

    private Optional<AdminReportDetailDto> findAdminCommentDetail(AdminReportDto report) {
        return commentRepository.findReportDetailsByIds(List.of(report.getTargetId()))
                .stream()
                .findFirst()
                .map(comment -> new AdminReportDetailDto(
                        report,
                        comment.getRecipeId(),
                        comment.getRecipeName(),
                        comment.getAuthorUsername(),
                        comment.getText(),
                        null,
                        comment.isRecipeVisible()
                ));
    }

    private boolean alreadyReported(Report report) {
        return reportRepository.existsByReporter_IdAndTargetTypeAndTargetIdAndPhotoKey(
                report.getReporter().getId(),
                report.getTargetType(),
                report.getTargetId(),
                report.getPhotoKey()
        );
    }

    private boolean targetExists(ReportTargetType targetType, long targetId, String photoKey) {
        return switch (targetType) {
            case RECIPE -> recipeRepository.existsById(targetId);
            case PHOTO -> photoKey.isEmpty()
                    ? recipeRepository.findById(targetId)
                    .map(Recipe::getMainPhotoUrl)
                    .filter(StringUtils::hasText)
                    .isPresent()
                    : recipeMediaService.hasAdditionalPhoto(targetId, photoKey);
            case COMMENT -> commentRepository.existsByIdAndRecipe_RemovedAtIsNull(targetId);
        };
    }
    
    private boolean usesRecipeId(Report report) {
        return report.getTargetType() == ReportTargetType.RECIPE
                || report.getTargetType() == ReportTargetType.PHOTO;
    }

    private Optional<Report> submitReport(
            ReportTargetType targetType, long targetId, User reporter, String reason) {
        return submitReport(targetType, targetId, reporter, reason, "");
    }

    private Optional<Report> submitReport(
            ReportTargetType targetType, long targetId, User reporter, String reason, String photoKey) {

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A report reason is required.");
        }

        if (!targetExists(targetType, targetId, photoKey)) {
            return Optional.empty();
        }

        Report report = new Report(reporter, targetType, targetId, reason.strip(), photoKey);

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
