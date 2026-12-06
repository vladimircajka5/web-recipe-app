package com.cajkaisinovi.recipes.dto;

import com.cajkaisinovi.recipes.domain.Report;

public final class MyReportDto extends ReportDto {

    private final Long recipeId;
    private final String targetName;
    private final String commentAuthorUsername;
    private final String commentText;

    public MyReportDto(
            Report report,
            Long recipeId,
            String targetName,
            String commentAuthorUsername,
            String commentText) {
        super(report);
        this.recipeId = recipeId;
        this.targetName = targetName;
        this.commentAuthorUsername = commentAuthorUsername;
        this.commentText = commentText;
    }

    public Long getRecipeId() {
        return recipeId;
    }

    public String getTargetName() {
        return targetName;
    }

    public String getCommentAuthorUsername() {
        return commentAuthorUsername;
    }

    public String getCommentText() {
        return commentText;
    }
}