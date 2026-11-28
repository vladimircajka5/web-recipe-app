package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.dto.RecipeCardDto;
import com.cajkaisinovi.recipes.dto.RecipeDetailDto;
import com.cajkaisinovi.recipes.service.IRecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200", methods = RequestMethod.GET)
@RequestMapping("/api/recipes")
public class RecipeController {

    @Autowired
    private IRecipeService recipeService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RecipeCardDto>> getAll(
    		@RequestParam(value = "sort", required = false) String sort) {
    	
    	if(sort == null) {
            return new ResponseEntity<List<RecipeCardDto>>(recipeService.getAll(), HttpStatus.OK);
    	}
    	
    	if(sort.equals("newest")) {
    		return new ResponseEntity<List<RecipeCardDto>>(recipeService.getNewest(), HttpStatus.OK);
    	} 
    	else if (sort.equals("popular")) {
    		return new ResponseEntity<List<RecipeCardDto>>(recipeService.getPopular(), HttpStatus.OK);
    	}
        
    	return new ResponseEntity<List<RecipeCardDto>>(HttpStatus.BAD_REQUEST);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RecipeDetailDto> getOne(@PathVariable("id") Long id) {

        RecipeDetailDto recipe = this.recipeService.findById(id);

        if (recipe == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);

        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }
}