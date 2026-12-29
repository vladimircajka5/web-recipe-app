package com.cajkaisinovi.recipes.service.map.impl;

import static com.cajkaisinovi.recipes.service.geocoding.LocationUtils.cleanLocation;
import static com.cajkaisinovi.recipes.service.geocoding.LocationUtils.normalizeLocation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.dto.map.RecipeMapFilterDto;
import com.cajkaisinovi.recipes.dto.map.RecipeMapLocationDto;
import com.cajkaisinovi.recipes.dto.map.RecipeMapMode;
import com.cajkaisinovi.recipes.dto.rating.RatingSummaryDto;
import com.cajkaisinovi.recipes.repository.RatingRepository;
import com.cajkaisinovi.recipes.repository.classification.DishTypeRepository;
import com.cajkaisinovi.recipes.repository.classification.MealTypeRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.service.map.IRecipeMapService;

@Service
public class RecipeMapServiceImpl implements IRecipeMapService {

    // ===== Dependencies =====

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private DishTypeRepository dishTypeRepository;

    @Autowired
    private MealTypeRepository mealTypeRepository;


    // ===== Recipe map retrieval =====

    @Override
    @Transactional(readOnly = true)
    public List<RecipeMapLocationDto> getMapLocations(
            RecipeMapMode mode,
            RecipeMapFilterDto filters) {

        validateMapFilters(filters);

        boolean authorRegion = mode == RecipeMapMode.AUTHOR_REGION;

        List<Recipe> recipes = recipeRepository.findFilteredMapRecipes(
                authorRegion,
                filters.dishTypeId(),
                filters.mealTypeId(),
                filters.minPreparationTime(),
                filters.maxPreparationTime(),
                filters.minRating()
        );

        List<RecipeMapLocationDto> result = new ArrayList<>();

        for (Recipe recipe : recipes) {
            if (matchesLocationFilters(recipe, mode, filters)) {
                result.add(toMapLocationDto(recipe, authorRegion));
            }
        }

        return result;
    }


    // ===== Map location mapping =====

    private RecipeMapLocationDto toMapLocationDto(
            Recipe recipe,
            boolean authorRegion) {

        BigDecimal latitude = authorRegion
                ? recipe.getAuthorRegionLatitude()
                : recipe.getOriginLatitude();

        BigDecimal longitude = authorRegion
                ? recipe.getAuthorRegionLongitude()
                : recipe.getOriginLongitude();

        RatingSummaryDto rating =
                ratingRepository.findSummaryByRecipeId(recipe.getId());

        return new RecipeMapLocationDto(
                recipe.getId(),
                latitude,
                longitude,
                recipe.getMainPhotoUrl(),
                recipe.getName(),
                recipe.getAuthor().getUsername(),
                recipe.getDishType().getName(),
                recipe.getOrigin(),
                recipe.getOriginCountry(),
                recipe.getOriginRegion(),
                recipe.getOriginCity(),
                rating.averageRating()
        );
    }


    // ===== Map filter validation =====

    private void validateMapFilters(RecipeMapFilterDto filters) {

        if (filters.dishTypeId() != null
                && !dishTypeRepository.existsById(filters.dishTypeId())) {

            throw new IllegalArgumentException("Dish type not found.");
        }

        if (filters.mealTypeId() != null
                && !mealTypeRepository.existsById(filters.mealTypeId())) {

            throw new IllegalArgumentException("Meal type not found.");
        }
    }


    // ===== Location filters =====

    private boolean matchesLocationFilters(
            Recipe recipe,
            RecipeMapMode mode,
            RecipeMapFilterDto filters) {

        String country = cleanLocation(filters.country());
        String region = cleanLocation(filters.region());

        if (country == null && region == null) {
            return true;
        }

        String locationCountry;
        String locationRegion;

        if (mode == RecipeMapMode.AUTHOR_REGION) {
            locationCountry = extractCountry(recipe.getAuthorRegion());
            locationRegion = extractRegion(recipe.getAuthorRegion());

        } else {
            locationCountry = cleanLocation(recipe.getOriginCountry());
            locationRegion = cleanLocation(recipe.getOriginRegion());

            if (locationCountry == null
                    && locationRegion == null
                    && cleanLocation(recipe.getOriginCity()) == null) {

                locationCountry = extractCountry(recipe.getOrigin());
                locationRegion = extractRegion(recipe.getOrigin());
            }
        }

        return matchesLocationValue(locationCountry, country)
                && matchesLocationValue(locationRegion, region);
    }

    private boolean matchesLocationValue(String value, String filter) {
        return filter == null
                || normalizeLocation(value).equals(normalizeLocation(filter));
    }


    // ===== Location extraction =====

    private String extractCountry(String location) {
        String cleaned = cleanLocation(location);

        if (cleaned == null) {
            return null;
        }

        String[] parts = cleaned.split(",");

        return parts.length > 0
                ? cleanLocation(parts[parts.length - 1])
                : null;
    }

    private String extractRegion(String location) {
        String cleaned = cleanLocation(location);

        if (cleaned == null) {
            return null;
        }

        String[] parts = cleaned.split(",");

        return parts.length >= 3
                ? cleanLocation(parts[parts.length - 2])
                : null;
    }
}