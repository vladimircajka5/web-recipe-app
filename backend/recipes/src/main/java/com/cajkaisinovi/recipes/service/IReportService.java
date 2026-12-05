package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.User;

import java.util.Optional;

public interface IReportService {

    Optional<Report> submitRecipeReport(long recipeId, User reporter, String reason);
}