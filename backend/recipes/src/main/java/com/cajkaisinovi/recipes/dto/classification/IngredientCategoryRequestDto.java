package com.cajkaisinovi.recipes.dto.classification;

import java.time.LocalDateTime;

import com.cajkaisinovi.recipes.domain.classification.IngredientCategory;
import com.cajkaisinovi.recipes.domain.IngredientCategoryRequest;
import com.cajkaisinovi.recipes.domain.IngredientCategoryRequestStatus;
import com.cajkaisinovi.recipes.domain.user.User;

public class IngredientCategoryRequestDto {

	private final Long id;
    private final Long requesterId;
    private final String requesterUsername;
    private final String elementName;
    private final String suggestedCategoryName;
    private final String explanation;
    private final IngredientCategoryRequestStatus status;
    private final LocalDateTime createdAt;
    private final Long createdCategoryId;
    private final String createdCategoryName;
    private final Long decidedById;
    private final String decidedByUsername;
    private final LocalDateTime decidedAt;
    private final Long alternativeCategoryId;
    private final String alternativeCategoryName;
    private final String alternativeComment;

    public IngredientCategoryRequestDto(IngredientCategoryRequest request) {
        this.id = request.getId();
        this.requesterId = request.getRequester().getId();
        this.requesterUsername = request.getRequester().getUsername();
        this.elementName = request.getElementName();
        this.suggestedCategoryName = request.getSuggestedCategoryName();
        this.explanation = request.getExplanation();
        this.status = request.getStatus();
        this.createdAt = request.getCreatedAt();
        
        IngredientCategory category = request.getCreatedCategory();
        User administrator = request.getDecidedBy();

        this.createdCategoryId = category == null ? null : category.getId();
        this.createdCategoryName = category == null ? null : category.getName();
        this.decidedById = administrator == null ? null : administrator.getId();
        this.decidedByUsername = administrator == null ? null : administrator.getUsername();
        this.decidedAt = request.getDecidedAt();
        
        IngredientCategory alternative = request.getAlternativeCategory();

        this.alternativeCategoryId = alternative == null ? null : alternative.getId();
        this.alternativeCategoryName = alternative == null ? null : alternative.getName();
        this.alternativeComment = request.getAlternativeComment();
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
    
    public Long getCreatedCategoryId() {
        return createdCategoryId;
    }

    public String getCreatedCategoryName() {
        return createdCategoryName;
    }

    public Long getDecidedById() {
        return decidedById;
    }

    public String getDecidedByUsername() {
        return decidedByUsername;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }
    
    public Long getAlternativeCategoryId() {
        return alternativeCategoryId;
    }

    public String getAlternativeCategoryName() {
        return alternativeCategoryName;
    }

    public String getAlternativeComment() {
        return alternativeComment;
    }
}
