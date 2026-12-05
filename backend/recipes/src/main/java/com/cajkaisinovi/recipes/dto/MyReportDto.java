package com.cajkaisinovi.recipes.dto;

import com.cajkaisinovi.recipes.domain.Report;

public final class MyReportDto extends ReportDto {

    private final String targetName;

    public MyReportDto(Report report, String targetName) {
        super(report);
        this.targetName = targetName;
    }

    public String getTargetName() {
        return targetName;
    }
}