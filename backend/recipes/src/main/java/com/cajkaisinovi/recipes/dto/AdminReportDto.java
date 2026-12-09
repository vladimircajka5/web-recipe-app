package com.cajkaisinovi.recipes.dto;

import com.cajkaisinovi.recipes.domain.Report;

public final class AdminReportDto extends ReportDto {

    private final String reporterUsername;

    public AdminReportDto(Report report) {
        super(report);
        this.reporterUsername = report.getReporter().getUsername();
    }

    public String getReporterUsername() {
        return reporterUsername;
    }
}