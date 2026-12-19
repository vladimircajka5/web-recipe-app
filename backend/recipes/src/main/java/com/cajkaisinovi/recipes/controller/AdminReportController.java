package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.domain.report.ReportStatus;
import com.cajkaisinovi.recipes.dto.*;
import com.cajkaisinovi.recipes.dto.report.AcceptReportDto;
import com.cajkaisinovi.recipes.dto.report.AdminReportDetailDto;
import com.cajkaisinovi.recipes.dto.report.AdminReportDto;
import com.cajkaisinovi.recipes.dto.report.RejectReportDto;
import com.cajkaisinovi.recipes.exception.ReportDecisionConflictException;
import com.cajkaisinovi.recipes.service.IReportService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportController {

    @Autowired
    private IReportService reportService;

    @GetMapping
    public ResponseEntity<PageResponseDto<AdminReportDto>> getReports(
            @RequestParam(name = "status", required = false) ReportStatus status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            return ResponseEntity.badRequest().build();
        }

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AdminReportDto> reports = reportService.findReportsForAdministration(status, pageable);

        return ResponseEntity.ok(new PageResponseDto<>(reports));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminReportDetailDto> getReport(@PathVariable("id") Long id) {
        return ResponseEntity.of(reportService.findReportForAdministration(id));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<AdminReportDto> rejectReport(@PathVariable("id") Long id, @Valid @RequestBody RejectReportDto request) {
        return ResponseEntity.of(reportService.rejectReport(id, request.rejectionReason()));
    }

    @PatchMapping("/{id}/accept")
    public ResponseEntity<AdminReportDto> acceptReport(
            @PathVariable("id") Long id,
            @RequestBody(required = false) AcceptReportDto request) {
        boolean removeContent = request != null && request.removeContent();
        return ResponseEntity.of(reportService.acceptReport(id, removeContent));
    }

    @ExceptionHandler(ReportDecisionConflictException.class)
    public ResponseEntity<Map<String, String>> handleDecisionConflict(ReportDecisionConflictException exception) {
        return new ResponseEntity<Map<String, String>>(Map.of("message", exception.getMessage()), HttpStatus.CONFLICT);
    }
}