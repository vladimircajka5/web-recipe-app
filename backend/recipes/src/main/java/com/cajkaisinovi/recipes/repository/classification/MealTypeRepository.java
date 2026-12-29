package com.cajkaisinovi.recipes.repository.classification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.cajkaisinovi.recipes.domain.classification.MealType;

public interface MealTypeRepository extends JpaRepository<MealType, Long> {
	
	boolean existsByNameIgnoreCase(String name);
	boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
	Page<MealType> findByNameContainingIgnoreCase(String name, Pageable pagable);
}
