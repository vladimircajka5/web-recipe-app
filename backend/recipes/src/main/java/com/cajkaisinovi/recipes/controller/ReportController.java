package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.CreateReportDto;
import com.cajkaisinovi.recipes.dto.ReportDto;
import com.cajkaisinovi.recipes.exception.DuplicateReportException;
import com.cajkaisinovi.recipes.service.IReportService;
import jakarta.validation.Valid;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ReportController {

	@Autowired
    private IReportService reportService;

    @PostMapping(
            value = "/recipes/{recipeId}/reports",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReportDto> submitRecipeReport(
            @PathVariable("recipeId") long recipeId,
            @Valid @RequestBody CreateReportDto dto,
            @AuthenticationPrincipal User reporter) {

        return reportService.submitRecipeReport(recipeId, reporter, dto.getReason())
                .map(report -> new ResponseEntity<ReportDto>(new ReportDto(report), HttpStatus.CREATED))
                .orElseGet(() -> new ResponseEntity<ReportDto>(HttpStatus.NOT_FOUND));
    }
    
    @ExceptionHandler(DuplicateReportException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateReport(DuplicateReportException exception) {
        return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.CONFLICT);
    }
}