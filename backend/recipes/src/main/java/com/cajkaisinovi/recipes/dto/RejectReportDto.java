package com.cajkaisinovi.recipes.dto;

import jakarta.validation.constraints.NotBlank;

public record RejectReportDto(
        @NotBlank(message = "Enter a rejection reason.") String rejectionReason
) {
}
