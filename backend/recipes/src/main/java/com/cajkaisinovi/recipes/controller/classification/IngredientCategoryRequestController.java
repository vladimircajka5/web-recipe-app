package com.cajkaisinovi.recipes.controller.classification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.classification.CreateIngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.classification.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.service.classification.IIngredientCategoryRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ingredient-category-requests")
public class IngredientCategoryRequestController {

    @Autowired
    private IIngredientCategoryRequestService requestService;


    // ===== Request submission =====

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> submitRequest(
            @Valid @RequestBody CreateIngredientCategoryRequestDto dto,
            BindingResult bindingResult,
            @AuthenticationPrincipal User requester) {

        if (bindingResult.hasErrors()) {
            return CategoryRequestResponses.validationError(bindingResult);
        }

        IngredientCategoryRequestDto saved = requestService.submitRequest(requester, dto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }


    // ===== User requests =====

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getMyRequests(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @AuthenticationPrincipal User requester) {

        if (CategoryRequestResponses.invalidPagination(page, size, 50)) {
            return CategoryRequestResponses.badRequest("Invalid page or size. Size must be between 1 and 50.");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );

        Page<IngredientCategoryRequestDto> result = requestService.findMyRequests(requester.getId(), pageable);
        return ResponseEntity.ok(new PageResponseDto<>(result));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getMyRequest(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal User requester) {

        return CategoryRequestResponses.fromRequest(
                requestService.findMyRequest(id, requester.getId()).orElse(null));
    }
}