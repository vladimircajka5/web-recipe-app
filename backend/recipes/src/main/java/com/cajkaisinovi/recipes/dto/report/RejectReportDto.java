package com.cajkaisinovi.recipes.dto.report;

import jakarta.validation.constraints.NotBlank;

public record RejectReportDto(
        @NotBlank(message = "Enter a rejection reason.") String rejectionReason
) {
}
