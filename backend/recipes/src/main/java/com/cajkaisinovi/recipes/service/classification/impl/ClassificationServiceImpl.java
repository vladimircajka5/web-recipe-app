package com.cajkaisinovi.recipes.service.classification.impl;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;

import com.cajkaisinovi.recipes.service.classification.IClassificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cajkaisinovi.recipes.domain.classification.Allergen;
import com.cajkaisinovi.recipes.domain.classification.DietaryType;
import com.cajkaisinovi.recipes.domain.classification.DishType;
import com.cajkaisinovi.recipes.domain.classification.IngredientCategory;
import com.cajkaisinovi.recipes.domain.classification.MealType;
import com.cajkaisinovi.recipes.dto.classification.CreateClassificationDto;
import com.cajkaisinovi.recipes.exception.ClassificationConflictException;
import com.cajkaisinovi.recipes.repository.classification.AllergenRepository;
import com.cajkaisinovi.recipes.repository.classification.DietaryTypeRepository;
import com.cajkaisinovi.recipes.repository.classification.DishTypeRepository;
import com.cajkaisinovi.recipes.repository.classification.IngredientCategoryRepository;
import com.cajkaisinovi.recipes.repository.classification.MealTypeRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;

@Service
public class ClassificationServiceImpl implements IClassificationService {

    @Autowired
    private MealTypeRepository mealTypeRepository;

    @Autowired
    private DishTypeRepository dishTypeRepository;

    @Autowired
    private DietaryTypeRepository dietaryTypeRepository;

    @Autowired
    private IngredientCategoryRepository ingredientCategoryRepository;

    @Autowired
    private AllergenRepository allergenRepository;

    @Autowired
    private RecipeRepository recipeRepository;


    // ===== Meal types =====

    @Override
    public List<MealType> getMealTypes() {
        return mealTypeRepository.findAll();
    }

    @Override
    public Page<MealType> searchMealTypes(String search, int page, int size, String sortBy, String sortDirection) {

        Pageable pageable = createPageable(page, size, sortBy, sortDirection);
        return mealTypeRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
    }

    @Override
    public MealType createMealType(CreateClassificationDto dto) {
        return createClassification(
                dto,
                mealTypeRepository::existsByNameIgnoreCase,
                name -> mealTypeRepository.save(new MealType(name))
        );
    }

    @Override
    @Transactional
    public MealType updateMealType(Long id, CreateClassificationDto dto) {
        return updateClassification(
                id,
                dto,
                mealTypeRepository,
                mealTypeRepository::existsByNameIgnoreCaseAndIdNot,
                MealType::setName,
                "Meal type with this name already exists."
        );
    }

    @Override
    @Transactional
    public boolean deleteMealType(Long id) {
        return deleteRecipeType(
                id,
                mealTypeRepository,
                recipeRepository::existsByMealTypeId,
                "Meal type"
        );
    }


    // ===== Dish types =====

    @Override
    public List<DishType> getDishTypes() {
        return dishTypeRepository.findAll();
    }

    @Override
    public Page<DishType> searchDishTypes(String search, int page, int size, String sortBy, String sortDirection) {

        Pageable pageable = createPageable(page, size, sortBy, sortDirection);
        return dishTypeRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
    }

    @Override
    public DishType createDishType(CreateClassificationDto dto) {
        return createClassification(
                dto,
                dishTypeRepository::existsByNameIgnoreCase,
                name -> dishTypeRepository.save(new DishType(name))
        );
    }

    @Override
    @Transactional
    public DishType updateDishType(Long id, CreateClassificationDto dto) {
        return updateClassification(
                id,
                dto,
                dishTypeRepository,
                dishTypeRepository::existsByNameIgnoreCaseAndIdNot,
                DishType::setName,
                "Dish type with this name already exists."
        );
    }

    @Override
    @Transactional
    public boolean deleteDishType(Long id) {
        return deleteRecipeType(
                id,
                dishTypeRepository,
                recipeRepository::existsByDishTypeId,
                "Dish type"
        );
    }


    // ===== Dietary types =====

    @Override
    public List<DietaryType> getDietaryTypes() {
        return dietaryTypeRepository.findAll();
    }

    @Override
    public Page<DietaryType> searchDietaryTypes(String search, int page, int size, String sortBy, String sortDirection) {

        Pageable pageable = createPageable(page, size, sortBy, sortDirection);
        return dietaryTypeRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
    }

    @Override
    public DietaryType createDietaryType(CreateClassificationDto dto) {
        return createClassification(
                dto,
                dietaryTypeRepository::existsByNameIgnoreCase,
                name -> dietaryTypeRepository.save(new DietaryType(name))
        );
    }

    @Override
    @Transactional
    public DietaryType updateDietaryType(Long id, CreateClassificationDto dto) {
        return updateClassification(
                id,
                dto,
                dietaryTypeRepository,
                dietaryTypeRepository::existsByNameIgnoreCaseAndIdNot,
                DietaryType::setName,
                "Dietary type with this name already exists."
        );
    }

    @Override
    @Transactional
    public boolean deleteDietaryType(Long id) {
        return deleteRecipeType(
                id,
                dietaryTypeRepository,
                recipeRepository::existsByDietaryTypeId,
                "Dietary type"
        );
    }


    // ===== Ingredient categories =====

    @Override
    public List<IngredientCategory> getIngredientCategories() {
        return ingredientCategoryRepository.findAll();
    }

    @Override
    public Page<IngredientCategory> searchIngredientCategories(String search, int page, int size, String sortBy, String sortDirection) {

        Pageable pageable = createPageable(page, size, sortBy, sortDirection);
        return ingredientCategoryRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
    }

    @Override
    public IngredientCategory createIngredientCategory(CreateClassificationDto dto) {
        return createClassification(
                dto,
                ingredientCategoryRepository::existsByNameIgnoreCase,
                name -> ingredientCategoryRepository.save(new IngredientCategory(name))
        );
    }

    @Override
    @Transactional
    public IngredientCategory updateIngredientCategory(Long id, CreateClassificationDto dto) {
        return updateClassification(
                id,
                dto,
                ingredientCategoryRepository,
                ingredientCategoryRepository::existsByNameIgnoreCaseAndIdNot,
                IngredientCategory::setName,
                "Ingredient Category with this name already exists."
        );
    }

    @Override
    @Transactional
    public boolean deleteIngredientCategory(Long id) {
        return deleteClassification(ingredientCategoryRepository.findById(id), ingredientCategoryRepository);
    }


    // ===== Allergens =====

    @Override
    public List<Allergen> getAllergens() {
        return allergenRepository.findAll();
    }

    @Override
    public Page<Allergen> searchAllergens(String search, int page, int size, String sortBy, String sortDirection) {

        Pageable pageable = createPageable(page, size, sortBy, sortDirection);
        return allergenRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
    }

    @Override
    public Allergen createAllergen(CreateClassificationDto dto) {
        return createClassification(
                dto,
                allergenRepository::existsByNameIgnoreCase,
                name -> allergenRepository.saveAndFlush(new Allergen(name))
        );
    }

    @Override
    @Transactional
    public Allergen updateAllergen(Long id, CreateClassificationDto dto) {
        return updateClassification(
                id,
                dto,
                allergenRepository,
                allergenRepository::existsByNameIgnoreCaseAndIdNot,
                Allergen::setName,
                "Allergen with this name already exists"
        );
    }

    @Override
    @Transactional
    public boolean deleteAllergen(Long id) {
        return deleteClassification(allergenRepository.findById(id), allergenRepository);
    }


    // ===== Classification helpers =====

    private Pageable createPageable(int page, int size, String sortBy, String sortDirection) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);

        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by("id"));
        }

        return PageRequest.of(page, size, sort);
    }

    private <T> T createClassification(
            CreateClassificationDto dto,
            Predicate<String> existsByName,
            Function<String, T> createOperation) {

        String name = dto.getName().trim();

        if (existsByName.test(name)) {
            return null;
        }

        return createOperation.apply(name);
    }

    private <T> T updateClassification(
            Long id,
            CreateClassificationDto dto,
            JpaRepository<T, Long> repository,
            BiPredicate<String, Long> existsByNameAndIdNot,
            BiConsumer<T, String> setName,
            String duplicateMessage) {

        Optional<T> found = repository.findById(id);

        if (found.isEmpty()) {
            return null;
        }

        String name = dto.getName().trim();

        if (existsByNameAndIdNot.test(name, id)) {
            throw new ClassificationConflictException(duplicateMessage);
        }

        T entity = found.get();
        setName.accept(entity, name);

        return repository.saveAndFlush(entity);
    }

    // Recipe types cannot be deleted while referenced by recipes.
    private <T> boolean deleteRecipeType(
            Long id,
            JpaRepository<T, Long> repository,
            Predicate<Long> usedByRecipes,
            String entityName) {

        Optional<T> found = repository.findById(id);

        if (found.isPresent() && usedByRecipes.test(id)) {
            throw new ClassificationConflictException(entityName + " cannot be deleted because it is used by recipes.");
        }

        return deleteClassification(found, repository);
    }

    private <T> boolean deleteClassification(Optional<T> found, JpaRepository<T, Long> repository) {

        if (found.isEmpty()) {
            return false;
        }
        repository.delete(found.get());
        repository.flush();

        return true;
    }
}