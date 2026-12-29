package com.cajkaisinovi.recipes.controller.classification;

import java.util.Map;
import java.util.Optional;

import com.cajkaisinovi.recipes.dto.PageResponseDto;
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
import com.cajkaisinovi.recipes.dto.CreateIngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.service.IIngredientCategoryRequestService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ingredient-category-requests")
public class IngredientCategoryRequestController {

    @Autowired
    private IIngredientCategoryRequestService requestService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> submitRequest(
            @Valid @RequestBody CreateIngredientCategoryRequestDto dto,
            BindingResult bindingResult,
            @AuthenticationPrincipal User requester) {

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();

            return new ResponseEntity<>(Map.of("message", message), HttpStatus.BAD_REQUEST);
        }

        IngredientCategoryRequestDto saved = requestService.submitRequest(requester, dto);

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getMyRequest(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal User requester) {

        Optional<IngredientCategoryRequestDto> request = requestService.findMyRequest(id, requester.getId());

        if (request.isEmpty()) {
            return new ResponseEntity<>(Map.of("message", "Category request not found."), HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(request.get(), HttpStatus.OK);
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getMyRequests(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @AuthenticationPrincipal User requester) {
		
        if (page < 0 || size < 1 || size > 50 || (long) page * size > Integer.MAX_VALUE) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );

        Page<IngredientCategoryRequestDto> result =
                requestService.findMyRequests(requester.getId(), pageable);

        return new ResponseEntity<>(new PageResponseDto<>(result), HttpStatus.OK);
    }
}
