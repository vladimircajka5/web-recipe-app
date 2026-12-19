package com.cajkaisinovi.recipes.dto.report;

public record AdminReportDetailDto(
        AdminReportDto report,
        Long recipeId,
        String recipeName,
        String contentAuthorUsername,
        String contentText,
        String photoUrl,
        boolean recipeVisible
) {
}