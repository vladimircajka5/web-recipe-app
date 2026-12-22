package com.cajkaisinovi.recipes.controller.user;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.recipe.RecipeCardDto;
import com.cajkaisinovi.recipes.service.recipe.IFavoriteRecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

// Handles the authenticated user's private favorite recipes
@RestController
@RequestMapping("/api/users/me/favorites")
@PreAuthorize("isAuthenticated()")
public class FavoriteRecipeController {

    // ===== Dependencies =====

    @Autowired
    private IFavoriteRecipeService favoriteRecipeService;


    // ===== Favorite retrieval =====

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RecipeCardDto>> getFavorites(@AuthenticationPrincipal User user) {
        List<RecipeCardDto> recipes = favoriteRecipeService.findFavorites(user.getId());

        // OK
        return new ResponseEntity<>(recipes, HttpStatus.OK);
    }


    // ===== Favorite management =====

    @PutMapping("/{recipeId}")
    public ResponseEntity<Void> addFavorite(@PathVariable("recipeId") Long recipeId, @AuthenticationPrincipal User user) {
        favoriteRecipeService.updateFavorite(user.getId(), recipeId, true);

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/{recipeId}")
    public ResponseEntity<Void> removeFavorite(@PathVariable("recipeId") Long recipeId, @AuthenticationPrincipal User user) {
        favoriteRecipeService.updateFavorite(user.getId(), recipeId, false);

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    // ===== Error handling =====

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Void> handleNotFound(NoSuchElementException exception) {
        // NOT_FOUND
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}