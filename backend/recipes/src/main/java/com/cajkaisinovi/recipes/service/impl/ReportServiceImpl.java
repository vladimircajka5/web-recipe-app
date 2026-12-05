package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.ReportTargetType;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.repository.RecipeRepository;
import com.cajkaisinovi.recipes.repository.ReportRepository;
import com.cajkaisinovi.recipes.service.IReportService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
        return Optional.of(reportRepository.save(report));
    }
}