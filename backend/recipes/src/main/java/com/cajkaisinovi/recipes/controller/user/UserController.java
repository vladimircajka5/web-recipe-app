package com.cajkaisinovi.recipes.controller.user;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.recipe.RecipeDetailDto;
import com.cajkaisinovi.recipes.dto.user.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import com.cajkaisinovi.recipes.service.recipe.IRecipeService;
import com.cajkaisinovi.recipes.service.user.IUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

// Handles user profiles and their published recipes
@RestController
@RequestMapping("/api/users")
public class UserController {

    // ===== Dependencies =====

    @Autowired
    private IUserService userService;

    @Autowired
    private IRecipeService recipeService;


    // ===== User profiles =====

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> getOne(@PathVariable("id") Long id) {
        UserDto one = this.userService.findById(id);

        // NOT_FOUND
        if (one == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // OK
        return new ResponseEntity<>(one, HttpStatus.OK);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateProfile(
            @PathVariable("id") Long id,
            @Valid @RequestPart("profile") UpdateUserProfileDto dto,
            @RequestPart(value = "profilePicture", required = false) MultipartFile profilePicture,
            @AuthenticationPrincipal User user) {
        try {
            UserDto updated = this.userService.updateProfile(id, user.getId(), dto, profilePicture);

            // NOT_FOUND
            if (updated == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            // OK
            return new ResponseEntity<>(updated, HttpStatus.OK);

        } catch (AccessDeniedException exception) {
            // FORBIDDEN
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);

        } catch (IllegalArgumentException exception) {
            // BAD_REQUEST
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }


    // ===== Profile picture =====

    @GetMapping("/{id}/media/{mediaId}")
    public ResponseEntity<Resource> getProfilePicture(@PathVariable("id") Long id, @PathVariable("mediaId") String mediaId) {
        try {
            MediaFile media = userService.findProfilePicture(id, mediaId);
            Resource resource = new ByteArrayResource(media.getContent());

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


    // ===== Published recipes =====

    @GetMapping(value = "/{id}/recipes", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RecipeDetailDto>> getRecipes(@PathVariable("id") Long id) {
        List<RecipeDetailDto> recipes = this.recipeService.findByAuthorId(id);

        // NOT_FOUND
        if (recipes == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // OK
        return new ResponseEntity<>(recipes, HttpStatus.OK);
    }
}
