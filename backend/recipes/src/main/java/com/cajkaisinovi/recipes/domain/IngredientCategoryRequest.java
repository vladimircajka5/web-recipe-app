package com.cajkaisinovi.recipes.domain;

import java.time.LocalDateTime;

import com.cajkaisinovi.recipes.domain.classification.IngredientCategory;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.exception.CategoryRequestConflictException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "ingredient_category_requests")
public class IngredientCategoryRequest {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "requester_id", nullable = false)
	private User requester;
	
	@NotBlank
	@Size(max = 255)
	@Column(name = "element_name", nullable = false, length = 255)
	private String elementName;
	
	@NotBlank
	@Size(max = 255)
	@Column(name = "suggested_category_name", nullable = false, length = 255)
	private String suggestedCategoryName;
	
	@Size(max = 2000)
	@Column(length = 2000)
	private String explanation;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private IngredientCategoryRequestStatus status;
	
	@Column(name = "created_at", nullable = false, updatable=false)
	private LocalDateTime createdAt;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "created_category_id")
	private IngredientCategory createdCategory;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "decided_by_id")
	private User decidedBy;

	@Column(name = "decided_at")
	private LocalDateTime decidedAt;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "alternative_category_id")
	private IngredientCategory alternativeCategory;
	
	@Size(max = 2000)
	@Column(name = "alternative_comment", length = 2000)
	private String alternativeComment;
	
	protected IngredientCategoryRequest() {}
	
	public IngredientCategoryRequest(User requester, String elementName, String suggestedName, String explanation) {
		this.requester = requester;
		this.elementName = elementName;
		this.suggestedCategoryName = suggestedName;
		this.explanation = explanation;
		this.status = IngredientCategoryRequestStatus.PENDING;
	}
	
	@PrePersist
	private void onCreate() {
		createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public User getRequester() {
		return requester;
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
	
	public IngredientCategory getCreatedCategory() {
	    return createdCategory;
	}

	public User getDecidedBy() {
	    return decidedBy;
	}

	public LocalDateTime getDecidedAt() {
	    return decidedAt;
	}
	
	public IngredientCategory getAlternativeCategory() {
	    return alternativeCategory;
	}

	public String getAlternativeComment() {
	    return alternativeComment;
	}
	
	public void approve(IngredientCategory category, User administrator) {
		ensurePending();
		
		if (category == null || administrator == null) {
			throw new IllegalArgumentException("Category and administrator are required.");
		}
		
		this.createdCategory = category;
		this.decidedBy = administrator;
		this.decidedAt = LocalDateTime.now();
		this.status = IngredientCategoryRequestStatus.APPROVED;
	}
	
	public void reject(User administrator) {
		ensurePending();
		
		if (administrator == null) {
			throw new IllegalArgumentException("Administrator is required.");
		}
		
		this.createdCategory = null;
		this.decidedBy = administrator;
		this.decidedAt = LocalDateTime.now();
		this.status = IngredientCategoryRequestStatus.REJECTED;
	}
	
	public void suggestAlternative(IngredientCategory category, String comment, User administrator) {
	    ensurePending();

	    if (category == null || administrator == null) {
	        throw new IllegalArgumentException("Category and administrator are required.");
	    }

	    if (category.getId() == null) {
	        throw new IllegalArgumentException("An existing ingredient category is required.");
	    }

	    this.alternativeCategory = category;
	    this.alternativeComment = comment == null || comment.isBlank() ? null : comment.strip();

	    this.createdCategory = null;
	    this.decidedBy = administrator;
	    this.decidedAt = LocalDateTime.now();
	    this.status = IngredientCategoryRequestStatus.ALTERNATIVE_SUGGESTED;
	}
	
	private void ensurePending() {
		if(this.status != IngredientCategoryRequestStatus.PENDING) {
			 throw new CategoryRequestConflictException("This category request has already been processed.");
		}
	}
}
