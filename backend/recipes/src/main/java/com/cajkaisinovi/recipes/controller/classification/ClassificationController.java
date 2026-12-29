package com.cajkaisinovi.recipes.controller.classification;

import com.cajkaisinovi.recipes.domain.classification.*;
import com.cajkaisinovi.recipes.dto.classification.CreateClassificationDto;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.exception.ClassificationConflictException;
import com.cajkaisinovi.recipes.service.classification.IClassificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongPredicate;

@RestController
@CrossOrigin(origins = "http://localhost:4200",
        methods = {
                RequestMethod.GET,
                RequestMethod.POST,
                RequestMethod.PUT,
                RequestMethod.DELETE
        })
@RequestMapping("/api")
public class ClassificationController {

    @Autowired
    private IClassificationService classificationService;

    // ===== Meal types =====

    @GetMapping(value = "/meal-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<MealType>> getMealTypes() {

        List<MealType> all = this.classificationService.getMealTypes();
        return new ResponseEntity<>(all, HttpStatus.OK);
    }

    @GetMapping(value = "/admin/meal-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> searchMealTypes(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "asc") String sortDirection) {

        return searchClassifications(
                search, page, size, sortBy, sortDirection,
                classificationService::searchMealTypes
        );
    }

    @PostMapping(
            value = "/meal-types",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> createMealType(@Valid @RequestBody CreateClassificationDto dto) {

        return createClassification(dto, classificationService::createMealType, "Meal type already exists");
    }

    @PutMapping(
            value = "/meal-types/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateMealType(@PathVariable("id") Long id, @Valid @RequestBody CreateClassificationDto dto) {

        return updateClassification(id, dto, classificationService::updateMealType, "Meal type");
    }

    @DeleteMapping("/meal-types/{id}")
    public ResponseEntity<?> deleteMealType(@PathVariable("id") Long id) {

        return deleteClassification(id, classificationService::deleteMealType, "Meal type");
    }


    // ===== Dish types =====

    @GetMapping(value = "/dish-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DishType>> getDishTypes() {

        List<DishType> all = this.classificationService.getDishTypes();
        return new ResponseEntity<>(all, HttpStatus.OK);
    }

    @GetMapping(value = "/admin/dish-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> searchDishTypes(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "asc") String sortDirection) {

        return searchClassifications(
                search, page, size, sortBy, sortDirection,
                classificationService::searchDishTypes
        );
    }

    @PostMapping(
            value = "/dish-types",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> createDishType(@Valid @RequestBody CreateClassificationDto dto) {

        return createClassification(dto, classificationService::createDishType, "Dish type with this name already exists.");
    }

    @PutMapping(
            value = "/dish-types/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateDishType(@PathVariable("id") Long id, @Valid @RequestBody CreateClassificationDto dto) {

        return updateClassification(id, dto, classificationService::updateDishType, "Dish type");
    }

    @DeleteMapping("/dish-types/{id}")
    public ResponseEntity<?> deleteDishType(@PathVariable("id") Long id) {

        return deleteClassification(id, classificationService::deleteDishType, "Dish type");
    }

    // ===== Dietary types =====

    @GetMapping(value = "/dietary-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DietaryType>> getDietaryTypes() {

        List<DietaryType> all = this.classificationService.getDietaryTypes();
        return new ResponseEntity<>(all, HttpStatus.OK);
    }

    @GetMapping(value = "/admin/dietary-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> searchDietaryTypes(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "asc") String sortDirection) {

        return searchClassifications(
                search, page, size, sortBy, sortDirection,
                classificationService::searchDietaryTypes
        );
    }

    @PostMapping(
            value = "/dietary-types",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> createDietaryType(@Valid @RequestBody CreateClassificationDto dto) {

        return createClassification(dto, classificationService::createDietaryType, "Dietary type with this name already exists.");
    }

    @PutMapping(
            value = "/dietary-types/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateDietaryType(@PathVariable("id") Long id, @Valid @RequestBody CreateClassificationDto dto) {

        return updateClassification(id, dto, classificationService::updateDietaryType, "Dietary type");
    }

    @DeleteMapping("/dietary-types/{id}")
    public ResponseEntity<?> deleteDietaryType(@PathVariable("id") Long id) {

        return deleteClassification(id, classificationService::deleteDietaryType, "Dietary type");
    }

    // ===== Ingredient categories =====

    @GetMapping(value = "/ingredient-categories", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IngredientCategory>> getIngredientCategories() {

        List<IngredientCategory> all = this.classificationService.getIngredientCategories();
        return new ResponseEntity<>(all, HttpStatus.OK);
    }

    @GetMapping(value = "/admin/ingredient-categories", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> searchIngredientCategories(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "asc") String sortDirection) {

        return searchClassifications(
                search, page, size, sortBy, sortDirection,
                classificationService::searchIngredientCategories
        );
    }

    @PostMapping(
            value = "/ingredient-categories",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> createIngredientCategory(@Valid @RequestBody CreateClassificationDto dto) {

        return createClassification(dto, classificationService::createIngredientCategory, "Ingredient category with this name already exists.");
    }

    @PutMapping(
            value = "/ingredient-categories/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateIngredientCategory(@PathVariable("id") Long id, @Valid @RequestBody CreateClassificationDto dto) {

        return updateClassification(id, dto, classificationService::updateIngredientCategory, "Ingredient category");
    }

    @DeleteMapping("/ingredient-categories/{id}")
    public ResponseEntity<?> deleteIngredientCategory(@PathVariable("id") Long id) {

        return deleteClassification(id, classificationService::deleteIngredientCategory, "Ingredient category");
    }

    // ===== Allergens =====

    @GetMapping(value = "/allergens", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Allergen>> getAllergens() {

        List<Allergen> all = this.classificationService.getAllergens();
        return new ResponseEntity<>(all, HttpStatus.OK);
    }

    @GetMapping(value = "/admin/allergens")
    public ResponseEntity<?> searchAllergens(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "asc") String sortDirection) {

        return searchClassifications(
                search, page, size, sortBy, sortDirection,
                classificationService::searchAllergens
        );
    }

    @PostMapping(value = "/allergens")
    public ResponseEntity<?> createAllergen(@Valid @RequestBody CreateClassificationDto dto) {

        return createClassification(dto, classificationService::createAllergen, "Allergen with this name already exists.");
    }

    @PutMapping(value = "/allergens/{id}")
    public ResponseEntity<?> updateAllergen(@PathVariable("id") Long id, @Valid @RequestBody CreateClassificationDto dto) {

        return updateClassification(id, dto, classificationService::updateAllergen, "Allergen");
    }

    @DeleteMapping("/allergens/{id}")
    public ResponseEntity<?> deleteAllergen(@PathVariable("id") Long id) {
        return deleteClassification(id, classificationService::deleteAllergen, "Allergen");
    }


    // ===== Classification helpers =====

    @FunctionalInterface
    private interface ClassificationSearch<T> {

        Page<T> search(
                String search,
                int page,
                int size,
                String sortBy,
                String sortDirection
        );
    }

    private <T> ResponseEntity<?> searchClassifications(
            String search,
            int page,
            int size,
            String sortBy,
            String sortDirection,
            ClassificationSearch<T> searchOperation) {

        if (page < 0 || size < 1 || size > 100) {
            return new ResponseEntity<>(
                    Map.of("message", "Page must be non-negative and size must be between 1 and 100."),
                    HttpStatus.BAD_REQUEST
            );
        }

        if (!List.of("id", "name").contains(sortBy)) {
            return new ResponseEntity<>(
                    Map.of("message", "Sort field must be id or name."),
                    HttpStatus.BAD_REQUEST
            );
        }

        if (!"asc".equalsIgnoreCase(sortDirection) && !"desc".equalsIgnoreCase(sortDirection)) {
            return new ResponseEntity<>(
                    Map.of("message", "Sort direction must be asc or desc."),
                    HttpStatus.BAD_REQUEST
            );
        }
        Page<T> result = searchOperation.search(
                search, page, size, sortBy, sortDirection
        );

        return new ResponseEntity<>(new PageResponseDto<>(result), HttpStatus.OK);
    }

    private <T> ResponseEntity<?> createClassification(
            CreateClassificationDto dto,
            Function<CreateClassificationDto, T> createOperation,
            String duplicateMessage) {

        try {
            T created = createOperation.apply(dto);

            if (created == null) {
                return new ResponseEntity<>(
                        Map.of("message", duplicateMessage),
                        HttpStatus.CONFLICT
                );
            }

            return new ResponseEntity<>(created, HttpStatus.CREATED);

        } catch (DataIntegrityViolationException exception) {
            return new ResponseEntity<>(
                    Map.of("message", duplicateMessage),
                    HttpStatus.CONFLICT
            );
        }
    }

    private <T> ResponseEntity<?> updateClassification(
            Long id,
            CreateClassificationDto dto,
            BiFunction<Long, CreateClassificationDto, T> updateOperation,
            String entityName) {

        try {
            T updated = updateOperation.apply(id, dto);

            if (updated == null) {
                return new ResponseEntity<>(
                        Map.of("message", entityName + " not found."),
                        HttpStatus.NOT_FOUND
                );
            }

            return new ResponseEntity<>(updated, HttpStatus.OK);

        } catch (DataIntegrityViolationException exception) {
            return new ResponseEntity<>(
                    Map.of("message", entityName + " with this name already exists."),
                    HttpStatus.CONFLICT
            );
        }
    }

    private ResponseEntity<?> deleteClassification(Long id, LongPredicate deleteOperation, String entityName) {

        try {
            boolean deleted = deleteOperation.test(id);

            if (!deleted) {
                return new ResponseEntity<>(
                        Map.of("message", entityName + " not found."),
                        HttpStatus.NOT_FOUND
                );
            }

            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        } catch (DataIntegrityViolationException exception) {
            return new ResponseEntity<>(
                    Map.of("message", entityName + " cannot be deleted because it is in use."),
                    HttpStatus.CONFLICT
            );
        }
    }

    @ExceptionHandler(ClassificationConflictException.class)
    public ResponseEntity<Map<String, String>> handleClassificationConflict(ClassificationConflictException exception) {
        return new ResponseEntity<>(
                Map.of("message", exception.getMessage()),
                HttpStatus.CONFLICT
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationError(MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult().getAllErrors().getFirst().getDefaultMessage();

        return new ResponseEntity<>(
                Map.of("message", message != null ? message : "Invalid request data."),
                HttpStatus.BAD_REQUEST
        );
    }
}