package com.cajkaisinovi.recipes.dto.recipe;

import com.cajkaisinovi.recipes.domain.recipe.PreparationType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class CreateRecipeStepDto {

    @Size(max = 255)
    private String title;

    @Size(max = 2000)
    private String description;

    @NotNull
    private PreparationType preparationType;

    @Positive
    private Integer duration;

    @Min(0)
    private int photoCount;

    @NotNull
    private List<@NotBlank String> retainedPhotoUrls = new ArrayList<>();


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public PreparationType getPreparationType() {
        return preparationType;
    }

    public void setPreparationType(PreparationType preparationType) {
        this.preparationType = preparationType;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public int getPhotoCount() {
        return photoCount;
    }

    public void setPhotoCount(int photoCount) {
        this.photoCount = photoCount;
    }

    public List<String> getRetainedPhotoUrls() {
        return retainedPhotoUrls;
    }

    public void setRetainedPhotoUrls(List<String> retainedPhotoUrls) {
        this.retainedPhotoUrls = retainedPhotoUrls;
    }
}