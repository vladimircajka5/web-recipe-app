package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.ReportDto;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IReportService {

    Optional<Report> submitRecipeReport(long recipeId, User reporter, String reason);
    
    Page<ReportDto> findMyReports(Long reporterId, Pageable pageable);
}