package com.cajkaisinovi.recipes.dto.classification;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class SuggestAlternativeCategoryDto {
	
	  @NotNull(message = "An alternative category is required.")
	  @Positive(message = "Category ID must be positive.")
	  private Long categoryId;
	  
	  @Size(max = 2000, message = "Comment must not exceed 2000 characters.")
	  private String comment;
	  
	  public SuggestAlternativeCategoryDto() {
	    }

	    public Long getCategoryId() {
	        return categoryId;
	    }

	    public void setCategoryId(Long categoryId) {
	        this.categoryId = categoryId;
	    }

	    public String getComment() {
	        return comment;
	    }

	    public void setComment(String comment) {
	        this.comment = comment;
	    }
}
