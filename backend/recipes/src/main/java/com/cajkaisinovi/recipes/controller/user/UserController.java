package com.cajkaisinovi.recipes.controller.user;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.recipe.RecipeDetailDto;
import com.cajkaisinovi.recipes.dto.user.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import com.cajkaisinovi.recipes.service.recipe.IRecipeService;
import com.cajkaisinovi.recipes.service.user.IUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200", methods = {RequestMethod.GET, RequestMethod.PUT})
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private IUserService userService;

    @Autowired
    private IRecipeService recipeService;

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> getOne(@PathVariable("id") Long id) {

        UserDto one = this.userService.findById(id);

        // NOT_FOUND
        if (one == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);

        // OK
        return new ResponseEntity<>(one, HttpStatus.OK);
    }

    @GetMapping(value = "/{id}/recipes", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RecipeDetailDto>> getRecipes(@PathVariable("id") Long id) {

        List<RecipeDetailDto> recipes = this.recipeService.findByAuthorId(id);

        // NOT_FOUND
        if (recipes == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);

        // OK
        return new ResponseEntity<>(recipes, HttpStatus.OK);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> updateProfile( @PathVariable("id") Long id, @Valid @RequestBody UpdateUserProfileDto dto, Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        if (!user.getId().equals(id)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        UserDto updated = this.userService.updateProfile(id, dto);

        if (updated == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(updated, HttpStatus.OK);
    }
}