package com.cajkaisinovi.recipes.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.CreateIngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.service.IIngredientCategoryRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ingredient-category-requests")
public class IngredientCategoryRequestController {
	
	 @Autowired
	    private IIngredientCategoryRequestService requestService;

	    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,produces = MediaType.APPLICATION_JSON_VALUE)
	    public ResponseEntity<?> submitRequest(
	            @Valid @RequestBody CreateIngredientCategoryRequestDto dto,
	            BindingResult bindingResult,
	            @AuthenticationPrincipal User requester) {

	        if (bindingResult.hasErrors()) {
	            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();

	            return new ResponseEntity<>(Map.of("message", message),HttpStatus.BAD_REQUEST);
	        }

	        IngredientCategoryRequestDto saved = requestService.submitRequest(requester,dto);

	        return new ResponseEntity<>(saved, HttpStatus.CREATED);
	    }

	    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	    public ResponseEntity<?> getMyRequest(
	            @PathVariable("id") Long id,
	            @AuthenticationPrincipal User requester) {

	        Optional<IngredientCategoryRequestDto> request = requestService.findMyRequest(id, requester.getId());

	        if (request.isEmpty()) {
	            return new ResponseEntity<>(Map.of("message", "Category request not found."),HttpStatus.NOT_FOUND);
	        }

	        return new ResponseEntity<>(request.get(), HttpStatus.OK);
	    }
}
