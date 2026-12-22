package com.cajkaisinovi.recipes.dto.report;

import com.cajkaisinovi.recipes.domain.report.Report;

public final class MyReportDto extends ReportDto {

    private final Long recipeId;
    private final String targetName;
    private final String commentAuthorUsername;
    private final String commentText;
    private final boolean recipeVisible;
    private final Boolean photoAvailable;

    public MyReportDto(
            Report report,
            Long recipeId,
            String targetName,
            String commentAuthorUsername,
            String commentText,
            boolean recipeVisible,
            Boolean photoAvailable) {
        super(report);
        this.recipeId = recipeId;
        this.targetName = targetName;
        this.commentAuthorUsername = commentAuthorUsername;
        this.commentText = commentText;
        this.recipeVisible = recipeVisible;
        this.photoAvailable = photoAvailable;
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

    public boolean isRecipeVisible() {
        return recipeVisible;
    }

    public Boolean getPhotoAvailable() {
        return photoAvailable;
    }
}