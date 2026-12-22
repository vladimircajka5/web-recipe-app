package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.domain.report.ReportStatus;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.report.CreateReportDto;
import com.cajkaisinovi.recipes.dto.report.MyReportDto;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.report.ReportDto;
import com.cajkaisinovi.recipes.exception.DuplicateReportException;
import com.cajkaisinovi.recipes.service.IReportService;
import jakarta.validation.Valid;

import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
                .map(report -> new ResponseEntity<>(new ReportDto(report), HttpStatus.CREATED))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    @PostMapping(
            value = "/recipes/{recipeId}/photo/reports",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReportDto> submitRecipePhotoReport(
            @PathVariable("recipeId") long recipeId,
            @Valid @RequestBody CreateReportDto dto,
            @AuthenticationPrincipal User reporter) {

        return reportService.submitRecipePhotoReport(recipeId, reporter, dto.getReason())
                .map(report -> new ResponseEntity<>(new ReportDto(report), HttpStatus.CREATED))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping(
            value = "/recipes/{recipeId}/photos/{photoId}/reports",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReportDto> submitAdditionalRecipePhotoReport(
            @PathVariable("recipeId") long recipeId,
            @PathVariable("photoId") UUID photoId,
            @Valid @RequestBody CreateReportDto dto,
            @AuthenticationPrincipal User reporter) {

        return reportService.submitAdditionalRecipePhotoReport(recipeId, photoId, reporter, dto.getReason())
                .map(report -> new ResponseEntity<>(new ReportDto(report), HttpStatus.CREATED))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    @PostMapping(
            value = "/comments/{commentId}/reports",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ReportDto> submitCommentReport(
            @PathVariable("commentId") long commentId,
            @Valid @RequestBody CreateReportDto dto,
            @AuthenticationPrincipal User reporter) {

        return reportService.submitCommentReport(commentId, reporter, dto.getReason())
                .map(report -> new ResponseEntity<>(new ReportDto(report), HttpStatus.CREATED))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    @ExceptionHandler(DuplicateReportException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateReport(DuplicateReportException exception) {
        return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.CONFLICT);
    }
    
    @GetMapping(value = "/reports/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PageResponseDto<MyReportDto>> getMyReports(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "status", required = false) ReportStatus status,
            @AuthenticationPrincipal User reporter) {

        if (page < 0 || size < 1 || size > 50 || (long) page * size > Integer.MAX_VALUE) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));

        return new ResponseEntity<>(reportService.findMyReports(reporter.getId(), status, pageable), HttpStatus.OK);
    }

    @GetMapping(value = "/reports/me/{reportId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MyReportDto> getMyReport(@PathVariable("reportId") Long reportId, @AuthenticationPrincipal User reporter) {

        return ResponseEntity.of(reportService.findMyReport(reportId, reporter.getId()));
    }
    
    @PatchMapping("/reports/{id}/withdraw")
    public ResponseEntity<Void> withdrawReport(
            @PathVariable("id") long reportId,
            @AuthenticationPrincipal User reporter) {

        return switch (reportService.withdrawReport(reportId, reporter.getId())) {
            case WITHDRAWN -> new ResponseEntity<>(HttpStatus.NO_CONTENT);
            case NOT_FOUND -> new ResponseEntity<>(HttpStatus.NOT_FOUND);
            case NOT_NEW -> new ResponseEntity<>(HttpStatus.CONFLICT);
        };
    }
}