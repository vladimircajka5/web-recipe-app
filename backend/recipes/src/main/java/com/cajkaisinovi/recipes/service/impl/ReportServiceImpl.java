package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.ReportTargetType;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.ReportDto;
import com.cajkaisinovi.recipes.exception.DuplicateReportException;
import com.cajkaisinovi.recipes.repository.RecipeRepository;
import com.cajkaisinovi.recipes.repository.ReportRepository;
import com.cajkaisinovi.recipes.service.IReportService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReportServiceImpl implements IReportService {
	
	@Autowired
    private ReportRepository reportRepository;
	
	@Autowired
    private RecipeRepository recipeRepository;

    @Override
    public Optional<Report> submitRecipeReport(long recipeId, User reporter, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A report reason is required.");
        }

        if (!recipeRepository.existsById(recipeId)) {
            return Optional.empty();
        }

        Report report = new Report(reporter, ReportTargetType.RECIPE, recipeId, reason.strip());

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
    public Page<ReportDto> findMyReports(Long reporterId, Pageable pageable) {
        return reportRepository.findByReporter_Id(reporterId, pageable).map(ReportDto::new);
    }
    
    private boolean alreadyReported(Report report) {
        return reportRepository.existsByReporter_IdAndTargetTypeAndTargetId(
                report.getReporter().getId(),
                report.getTargetType(),
                report.getTargetId()
        );
    }
}