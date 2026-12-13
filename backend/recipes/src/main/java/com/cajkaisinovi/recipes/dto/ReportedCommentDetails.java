package com.cajkaisinovi.recipes.dto;

public interface ReportedCommentDetails {
    Long getId();

    Long getRecipeId();

    String getRecipeName();

    String getAuthorUsername();

    String getText();

    boolean isRecipeVisible();
}
