package com.cajkaisinovi.recipes.dto.classification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateIngredientCategoryRequestDto {
	
	@NotBlank(message="An ingredient or element name is required.")
	@Size(max=255, message="Ingredient or element name must not exceed 255 characters.")
	private String elementName;
	
	@NotBlank(message="A suggested category name is required.")
    @Size(max=255,message="Suggested category name must not exceed 255 characters.")
    private String suggestedCategoryName;

    @Size(max=2000,message="Explanation must not exceed 2000 characters.")
    private String explanation;

	public String getElementName() {
		return elementName;
	}

	public void setElementName(String elementName) {
		this.elementName = elementName;
	}

	public String getSuggestedCategoryName() {
		return suggestedCategoryName;
	}

	public void setSuggestedCategoryName(String suggestedCategoryName) {
		this.suggestedCategoryName = suggestedCategoryName;
	}

	public String getExplanation() {
		return explanation;
	}

	public void setExplanation(String explanation) {
		this.explanation = explanation;
	}
    
    
}
