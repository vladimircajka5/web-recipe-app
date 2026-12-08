package com.cajkaisinovi.recipes.repository;

import java.util.Optional;

import com.cajkaisinovi.recipes.domain.IngredientCategoryRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientCategoryRequestRepository 
		extends JpaRepository<IngredientCategoryRequest, Long>{
	
	Optional<IngredientCategoryRequest> findByIdAndRequester_Id(Long id, Long requesterId);
	
}
