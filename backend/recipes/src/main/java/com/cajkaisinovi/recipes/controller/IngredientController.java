package com.cajkaisinovi.recipes.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.cajkaisinovi.recipes.dto.IngredientOptionDto;
import com.cajkaisinovi.recipes.service.IIngredientService;

@RestController
@CrossOrigin(origins = "http://localhost:4200", methods = RequestMethod.GET)
@RequestMapping("/api/ingredients")
public class IngredientController {

    @Autowired
    private IIngredientService ingredientService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IngredientOptionDto>> getIngredients() {
        List<IngredientOptionDto> ingredients = ingredientService.getIngredients();
        return new ResponseEntity<>(ingredients, HttpStatus.OK);
    }
}