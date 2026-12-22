package com.cajkaisinovi.recipes.dto.report;

import com.cajkaisinovi.recipes.domain.report.Report;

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