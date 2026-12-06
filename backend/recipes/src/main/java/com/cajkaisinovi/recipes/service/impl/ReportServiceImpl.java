package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.Comment;
import com.cajkaisinovi.recipes.domain.Recipe;
import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.ReportStatus;
import com.cajkaisinovi.recipes.domain.ReportTargetType;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.MyReportDto;
import com.cajkaisinovi.recipes.exception.DuplicateReportException;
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

    
    @Override
    public Page<MyReportDto> findMyReports(Long reporterId, Pageable pageable) {
        Page<Report> reports = reportRepository.findByReporter_Id(reporterId, pageable);

        List<Long> recipeIds = reports.getContent().stream()
                .filter(this::usesRecipeId)
                .map(Report::getTargetId)
                .distinct()
                .toList();

        Map<Long, String> recipeNames = new HashMap<>();
        if (!recipeIds.isEmpty()) {
            for (Recipe recipe : recipeRepository.findAllById(recipeIds)) {
                recipeNames.put(recipe.getId(), recipe.getName());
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
                return new MyReportDto(report, targetId, recipeNames.get(targetId), null, null);
            }

            Comment comment = commentsById.get(targetId);
            if (comment == null) {
                return new MyReportDto(report, null, null, null, null);
            }

            Recipe recipe = comment.getRecipe();
            return new MyReportDto(
                    report,
                    recipe.getId(),
                    recipe.getName(),
                    comment.getAuthor().getUsername(),
                    comment.getText()
            );
        });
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
    
    private boolean alreadyReported(Report report) {
        return reportRepository.existsByReporter_IdAndTargetTypeAndTargetId(
                report.getReporter().getId(),
                report.getTargetType(),
                report.getTargetId()
        );
    }
    
    private boolean targetExists(ReportTargetType targetType, long targetId) {
	    return switch (targetType) {
	        case RECIPE -> recipeRepository.existsById(targetId);
	        case PHOTO -> recipeRepository.findById(targetId)
	                .map(Recipe::getMainPhotoUrl)
	                .filter(url -> !url.isBlank())
	                .isPresent();
	        case COMMENT -> commentRepository.existsById(targetId);
	    };
	}
    
    private boolean usesRecipeId(Report report) {
        return report.getTargetType() == ReportTargetType.RECIPE
                || report.getTargetType() == ReportTargetType.PHOTO;
    }
}