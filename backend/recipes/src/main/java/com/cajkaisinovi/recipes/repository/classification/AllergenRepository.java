package com.cajkaisinovi.recipes.repository.classification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.cajkaisinovi.recipes.domain.classification.Allergen;

public interface AllergenRepository extends JpaRepository<Allergen, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    Page<Allergen> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
