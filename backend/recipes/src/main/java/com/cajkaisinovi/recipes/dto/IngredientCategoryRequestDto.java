package com.cajkaisinovi.recipes.dto;

import java.time.LocalDateTime;

import com.cajkaisinovi.recipes.domain.IngredientCategoryRequest;
import com.cajkaisinovi.recipes.domain.IngredientCategoryRequestStatus;

public class IngredientCategoryRequestDto {

	private final Long id;
    private final Long requesterId;
    private final String requesterUsername;
    private final String elementName;
    private final String suggestedCategoryName;
    private final String explanation;
    private final IngredientCategoryRequestStatus status;
    private final LocalDateTime createdAt;

    public IngredientCategoryRequestDto(IngredientCategoryRequest request) {
        this.id = request.getId();
        this.requesterId = request.getRequester().getId();
        this.requesterUsername = request.getRequester().getUsername();
        this.elementName = request.getElementName();
        this.suggestedCategoryName = request.getSuggestedCategoryName();
        this.explanation = request.getExplanation();
        this.status = request.getStatus();
        this.createdAt = request.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getRequesterId() {
        return requesterId;
    }

    public String getRequesterUsername() {
        return requesterUsername;
    }

    public String getElementName() {
        return elementName;
    }

    public String getSuggestedCategoryName() {
        return suggestedCategoryName;
    }

    public String getExplanation() {
        return explanation;
    }

    public IngredientCategoryRequestStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
