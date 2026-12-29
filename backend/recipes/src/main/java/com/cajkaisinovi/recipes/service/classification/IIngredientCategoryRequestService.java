package com.cajkaisinovi.recipes.service.classification;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.cajkaisinovi.recipes.domain.IngredientCategoryRequestStatus;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.classification.CreateIngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.classification.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.classification.SuggestAlternativeCategoryDto;

public interface IIngredientCategoryRequestService {

	// ===== User requests =====
	IngredientCategoryRequestDto submitRequest(User requester, CreateIngredientCategoryRequestDto dto);
	Page<IngredientCategoryRequestDto> findMyRequests(Long requesterId, Pageable pageable);
	Optional<IngredientCategoryRequestDto> findMyRequest(Long requestId, Long requesterId);

	// ===== Administration =====
	Page<IngredientCategoryRequestDto> searchRequestsForAdministration(String search, IngredientCategoryRequestStatus status, Pageable pageable);
	Optional<IngredientCategoryRequestDto> findRequestForAdministration(Long requestId);

	// ===== Request decisions =====
	Optional<IngredientCategoryRequestDto> approveRequest(Long requestId, User administrator);
	Optional<IngredientCategoryRequestDto> rejectRequest(Long requestId, User administrator);
	Optional<IngredientCategoryRequestDto> suggestAlternative(Long requestId, SuggestAlternativeCategoryDto dto, User administrator);
}