package com.cajkaisinovi.recipes.dto.report;

import jakarta.validation.constraints.NotBlank;

public class CreateReportDto {

    @NotBlank(message = "A report reason is required.")
    private String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}