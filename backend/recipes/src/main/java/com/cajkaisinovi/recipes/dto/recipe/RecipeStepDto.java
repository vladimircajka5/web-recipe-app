package com.cajkaisinovi.recipes.dto.recipe;

import com.cajkaisinovi.recipes.domain.recipe.PreparationType;
import com.cajkaisinovi.recipes.domain.recipe.RecipeStep;

import java.util.List;

// Preparation step information included in the recipe details response
public class RecipeStepDto {

    // ===== Attributes =====

    private final String title;
    private final String description;
    private final PreparationType preparationType;
    private final Integer duration;
    private final int position;
    private final List<String> photoUrls;


    // ===== Constructors =====

    public RecipeStepDto(RecipeStep step) {
        this.title = step.getTitle();
        this.description = step.getDescription();
        this.preparationType = step.getPreparationType();
        this.duration = step.getDuration();
        this.position = step.getPosition();
        this.photoUrls = List.copyOf(step.getPhotoUrls());
    }


    // ===== Getters =====

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public PreparationType getPreparationType() {
        return preparationType;
    }

    public Integer getDuration() {
        return duration;
    }

    public int getPosition() {
        return position;
    }

    public List<String> getPhotoUrls() {
        return photoUrls;
    }
}