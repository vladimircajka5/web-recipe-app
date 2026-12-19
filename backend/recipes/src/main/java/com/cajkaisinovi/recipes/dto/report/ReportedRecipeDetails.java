package com.cajkaisinovi.recipes.dto.report;

public interface ReportedRecipeDetails {

    Long getId();

    String getName();

    boolean isPubliclyVisible();

    String getAuthorUsername();

    String getDescription();

    String getMainPhotoUrl();
}