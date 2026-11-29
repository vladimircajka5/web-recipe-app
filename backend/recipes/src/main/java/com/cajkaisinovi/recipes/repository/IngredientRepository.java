package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    List<Ingredient> findAllByOrderByNameAscIdAsc();
}