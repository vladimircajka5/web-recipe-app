package com.cajkaisinovi.recipes.service;

import java.util.Optional;

import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.CreateIngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.IngredientCategoryRequestDto;

public interface IIngredientCategoryRequestService {
	
	IngredientCategoryRequestDto submitRequest(User requester, CreateIngredientCategoryRequestDto dto);
    
	Optional<IngredientCategoryRequestDto> findMyRequest(Long requestId, Long requesterId);
}
