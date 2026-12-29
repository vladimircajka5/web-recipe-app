package com.cajkaisinovi.recipes.controller.recipe;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.domain.recipe.PreparationType;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.map.RecipeMapLocationDto;
import com.cajkaisinovi.recipes.dto.map.RecipeMapMode;
import com.cajkaisinovi.recipes.dto.rating.MyRecipeRatingDto;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.rating.RateRecipeDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeCardDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeDetailDto;
import com.cajkaisinovi.recipes.dto.recipe.SaveRecipeDto;
import com.cajkaisinovi.recipes.service.map.IRecipeMapService;
import com.cajkaisinovi.recipes.service.recipe.IRecipeMediaService;
import com.cajkaisinovi.recipes.service.recipe.IRecipeService;
import com.cajkaisinovi.recipes.dto.map.RecipeMapFilterDto;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

// Handles recipe retrieval, discovery, modification, media and ratings
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    // ===== Dependencies =====

    @Autowired
    private IRecipeService recipeService;

    @Autowired
    private IRecipeMapService recipeMapService;

    @Autowired
    private IRecipeMediaService recipeMediaService;


    // ===== Recipe retrieval =====

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RecipeDetailDto> getOne(@PathVariable("id") Long id) {
        RecipeDetailDto recipe = recipeService.findById(id);

        // NOT_FOUND
        if (recipe == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // OK
        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }


    @GetMapping(value = "/{id}/modifications", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RecipeCardDto>> getModifications(@PathVariable("id") Long id) {
        List<RecipeCardDto> modifications = recipeService.findModifications(id);

        // NOT_FOUND
        if (modifications == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // OK
        return new ResponseEntity<>(modifications, HttpStatus.OK);
    }


    // ===== Recipe discovery =====

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PageResponseDto<RecipeCardDto>> getAll(
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "6") int size,
            @RequestParam(value = "ingredientIds", required = false) List<Long> ingredientIds,
            @RequestParam(value = "maxMissingIngredients", defaultValue = "0") int maxMissingIngredients,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "dishTypeId", required = false) Long dishTypeId,
            @RequestParam(value = "dietaryTypeId", required = false) Long dietaryTypeId,
            @RequestParam(value = "mealTypeId", required = false) Long mealTypeId,
            @RequestParam(value = "preparationType", required = false) PreparationType preparationType,
            @RequestParam(value = "minPreparationTime", required = false) Integer minPreparationTime,
            @RequestParam(value = "maxPreparationTime", required = false) Integer maxPreparationTime,
            @RequestParam(value = "excludedAllergenIds", required = false) List<Long> excludedAllergenIds) {

        try {
            PageResponseDto<RecipeCardDto> recipes = recipeService.getRecipes(
                    sort,
                    page,
                    size,
                    ingredientIds,
                    maxMissingIngredients,
                    name,
                    dishTypeId,
                    dietaryTypeId,
                    mealTypeId,
                    preparationType,
                    minPreparationTime,
                    maxPreparationTime,
                    excludedAllergenIds);

            // OK
            return new ResponseEntity<>(recipes, HttpStatus.OK);

        } catch (IllegalArgumentException exception) {
            // BAD_REQUEST
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }


    // ===== Recipe creation and modification =====

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createRecipe(
            @Valid @RequestPart("recipe") SaveRecipeDto dto,
            @RequestPart(value = "mainPhoto", required = false) MultipartFile mainPhoto,
            @RequestPart(value = "additionalPhotos", required = false) List<MultipartFile> additionalPhotos,
            @RequestPart(value = "video", required = false) MultipartFile video,
            @RequestPart(value = "stepPhotos", required = false) List<MultipartFile> stepPhotos,
            @AuthenticationPrincipal User user) {

        try {
            RecipeDetailDto created = recipeService.createRecipe(dto, user.getId(), mainPhoto, additionalPhotos, video, stepPhotos);

            // CREATED
            return new ResponseEntity<>(created, HttpStatus.CREATED);

        } catch (NoSuchElementException exception) {
            // NOT_FOUND
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);

        } catch (IllegalArgumentException exception) {
            // BAD_REQUEST
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateRecipe(
            @PathVariable("id") Long id,
            @Valid @RequestPart("recipe") SaveRecipeDto dto,
            @RequestPart(value = "mainPhoto", required = false) MultipartFile mainPhoto,
            @RequestPart(value = "additionalPhotos", required = false) List<MultipartFile> additionalPhotos,
            @RequestPart(value = "video", required = false) MultipartFile video,
            @RequestPart(value = "stepPhotos", required = false) List<MultipartFile> stepPhotos,
            @AuthenticationPrincipal User user) {

        try {
            RecipeDetailDto updated = recipeService.updateRecipe(
                    id, user.getId(), dto, mainPhoto, additionalPhotos, video, stepPhotos);

            // OK
            return new ResponseEntity<>(updated, HttpStatus.OK);

        } catch (NoSuchElementException exception) {
            // NOT_FOUND
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);

        } catch (SecurityException exception) {
            // FORBIDDEN
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.FORBIDDEN);

        } catch (IllegalArgumentException exception) {
            // BAD_REQUEST
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRecipe(@PathVariable("id") Long id, @AuthenticationPrincipal User user) {
        try {
            recipeService.deleteRecipe(id, user.getId());

            // NO_CONTENT
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        } catch (NoSuchElementException exception) {
            // NOT_FOUND
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);

        } catch (SecurityException exception) {
            // FORBIDDEN
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.FORBIDDEN);
        }
    }


    // ===== Recipe media =====

    @GetMapping("/{id}/media/{mediaId}")
    public ResponseEntity<Resource> getMedia(@PathVariable("id") Long id, @PathVariable("mediaId") String mediaId) {
        try {
            MediaFile media = recipeMediaService.findRecipeMedia(id, mediaId);

            Resource resource = new ByteArrayResource(media.getContent());

            // OK
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(media.getContentType()))
                    .cacheControl(CacheControl.noStore())
                    .header("X-Content-Type-Options", "nosniff")
                    .body(resource);

        } catch (NoSuchElementException exception) {
            // NOT_FOUND
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    // ===== Recipe ratings =====

    @GetMapping(value = "/{id}/rating", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MyRecipeRatingDto> getMyRating(@PathVariable("id") Long id, @AuthenticationPrincipal User user) {
        Optional<MyRecipeRatingDto> rating = recipeService.findMyRating(id, user.getId());

        // NOT_FOUND
        if (rating.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // OK
        return new ResponseEntity<>(rating.get(), HttpStatus.OK);
    }

    @PutMapping(value = "/{id}/rating", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> rateRecipe(
            @PathVariable("id") Long id,
            @Valid @RequestBody RateRecipeDto request,
            @AuthenticationPrincipal User user) {

        boolean saved = recipeService.rateRecipe(id, user.getId(), request.value());

        // NO_CONTENT or NOT_FOUND
        return new ResponseEntity<>(saved ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND);
    }


    // ===== Recipe Map =====

    @GetMapping(value = "/map", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getMapLocations(
            @RequestParam("mode") RecipeMapMode mode,
            @Valid @ModelAttribute RecipeMapFilterDto filters,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();

            return ResponseEntity.badRequest().body(
                    Map.of("message", message != null ? message : "Invalid map filter values.")
            );
        }

        try {
            List<RecipeMapLocationDto> locations = recipeMapService.getMapLocations(mode, filters);
            return ResponseEntity.ok(locations);

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", exception.getMessage())
            );
        }
    }

}
