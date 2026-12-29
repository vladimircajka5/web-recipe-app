package com.cajkaisinovi.recipes.repository.classification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.cajkaisinovi.recipes.domain.classification.DietaryType;

public interface DietaryTypeRepository extends JpaRepository<DietaryType, Long> {

	boolean existsByNameIgnoreCase(String name);
	boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
	Page<DietaryType> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
