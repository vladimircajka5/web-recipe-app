package com.cajkaisinovi.recipes.controller.classification;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;

import com.cajkaisinovi.recipes.dto.classification.IngredientCategoryRequestDto;

final class CategoryRequestResponses {

    private CategoryRequestResponses() {}
    static ResponseEntity<?> fromRequest(IngredientCategoryRequestDto request) {
        if (request == null) {
            return new ResponseEntity<>(
                    Map.of("message", "Category request not found."),
                    HttpStatus.NOT_FOUND
            );
        }
        return ResponseEntity.ok(request);
    }

    static ResponseEntity<Map<String, String>> badRequest(String message) {
        return ResponseEntity.badRequest().body(
                Map.of("message", message)
        );
    }

    static ResponseEntity<Map<String, String>> validationError(BindingResult bindingResult) {

        String message = bindingResult.getAllErrors().getFirst().getDefaultMessage();
        return badRequest(message != null ? message : "Invalid request data.");
    }

    static boolean invalidPagination(int page, int size, int maxSize) {
        return page < 0
                || size < 1
                || size > maxSize
                || (long) page * size > Integer.MAX_VALUE;
    }
}