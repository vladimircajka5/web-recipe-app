package com.cajkaisinovi.recipes.event;

import com.cajkaisinovi.recipes.dto.classification.IngredientCategoryRequestDto;

public record CategoryRequestSubmittedEvent(IngredientCategoryRequestDto request) {

}
