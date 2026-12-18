package com.cajkaisinovi.recipes.controller.recipe;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.*;
import com.cajkaisinovi.recipes.dto.recipe.CreateRecipeDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeCardDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeDetailDto;
import com.cajkaisinovi.recipes.service.recipe.IRecipeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

// Handles recipe retrieval, discovery, modification, media and ratings
@RestController
@CrossOrigin(
        origins = "http://localhost:4200",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE}
)
@RequestMapping("/api/recipes")
public class RecipeController {

    // ===== Constants =====

    private static final List<Integer> PAGE_SIZES = List.of(6, 12, 21);


    // ===== Dependencies =====

    @Autowired
    private IRecipeService recipeService;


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


    // ===== Recipe discovery =====

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PageResponseDto<RecipeCardDto>> getAll(
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "6") int size,
            @RequestParam(value = "ingredientIds", required = false) List<Long> ingredientIds) {

        // BAD_REQUEST
        if (!PAGE_SIZES.contains(size) || page < 0 || page > Integer.MAX_VALUE / size) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<RecipeCardDto> recipePage;

        if (sort == null) {
            recipePage = recipeService.getAll(pageable);

        } else if (sort.equals("newest")) {
            recipePage = recipeService.getNewest(pageable);

        } else if (sort.equals("popular")) {
            recipePage = recipeService.getPopular(pageable);

        } else if (sort.equals("can-prepare")) {
            if (ingredientIds != null) {
                for (Long id : ingredientIds) {
                    // BAD_REQUEST
                    if (id == null || id <= 0) {
                        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
                    }
                }
            }

            recipePage = recipeService.getRecipesICanPrepare(ingredientIds, pageable);

        } else {
            // BAD_REQUEST
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        PageResponseDto<RecipeCardDto> response = new PageResponseDto<>(recipePage);

        // OK
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    // ===== Recipe creation and modification =====

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createRecipe(@Valid @RequestBody CreateRecipeDto dto, Authentication authentication) {
        User user = (User) authentication.getPrincipal();

        try {
            RecipeDetailDto created = recipeService.createRecipe(dto, user.getId());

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

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createRecipeWithMedia(
            @Valid @RequestPart("recipe") CreateRecipeDto dto,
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
            @Valid @RequestPart("recipe") CreateRecipeDto dto,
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
            MediaFile media = recipeService.findRecipeMedia(id, mediaId);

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

        boolean saved = recipeService.rateRecipe(id, user.getId(), request.value().intValueExact());

        // NO_CONTENT or NOT_FOUND
        return new ResponseEntity<>(saved ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND);
    }
}