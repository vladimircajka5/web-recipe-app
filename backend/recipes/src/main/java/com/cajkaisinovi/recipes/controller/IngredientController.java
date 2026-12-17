package com.cajkaisinovi.recipes.controller;

import java.util.List;
import java.util.Map;

import com.cajkaisinovi.recipes.domain.MeasurementUnit;
import com.cajkaisinovi.recipes.dto.MeasurementUnitDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.cajkaisinovi.recipes.domain.Allergen;
import com.cajkaisinovi.recipes.dto.IngredientOptionDto;
import com.cajkaisinovi.recipes.dto.UpdateIngredientAllergensDto;
import com.cajkaisinovi.recipes.service.IIngredientService;

import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:4200", methods = {RequestMethod.GET, RequestMethod.PUT})
@RequestMapping("/api/ingredients")
public class IngredientController {

    @Autowired
    private IIngredientService ingredientService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IngredientOptionDto>> getIngredients() {
        List<IngredientOptionDto> ingredients = ingredientService.getIngredients();
        return new ResponseEntity<>(ingredients, HttpStatus.OK);
    }
    @GetMapping(value = "/measurement-units", produces = MediaType.APPLICATION_JSON_VALUE )
    public ResponseEntity<List<MeasurementUnitDto>> getMeasurementUnits() {

        List<MeasurementUnitDto> units = this.ingredientService.getMeasurementUnits();

        return new ResponseEntity<>(units, HttpStatus.OK);
    }
    
    @GetMapping(value = "/{id}/allergens",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getIngredientAllergens(@PathVariable("id") Long id) {

        List<Allergen> allergens = this.ingredientService.getIngredientAllergens(id);

        if (allergens == null) { return new ResponseEntity<>(Map.of("message", "Ingredient not found."),HttpStatus.NOT_FOUND); }

        return new ResponseEntity<>(allergens, HttpStatus.OK);
    }

    @PutMapping(
            value = "/{id}/allergens",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateIngredientAllergens(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateIngredientAllergensDto dto,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();

            return new ResponseEntity<>(Map.of("message", message),HttpStatus.BAD_REQUEST);
        }

        try {
            List<Allergen> allergens = this.ingredientService.updateIngredientAllergens(id, dto);

            if (allergens == null) {
                return new ResponseEntity<>(Map.of("message", "Ingredient not found."),HttpStatus.NOT_FOUND);
            }

            return new ResponseEntity<>(allergens, HttpStatus.OK);

        } catch (IllegalArgumentException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()),HttpStatus.BAD_REQUEST);

        } catch (DataIntegrityViolationException exception) {
            return new ResponseEntity<>(
                    Map.of("message","Could not save allergen associations. Refresh and try again."),
                    HttpStatus.CONFLICT);
        }
    }
}