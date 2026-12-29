package com.cajkaisinovi.recipes.controller.classification;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.cajkaisinovi.recipes.domain.IngredientCategoryRequestStatus;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.SuggestAlternativeCategoryDto;
import com.cajkaisinovi.recipes.exception.CategoryRequestConflictException;
import com.cajkaisinovi.recipes.service.IIngredientCategoryRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/ingredient-category-requests")
@PreAuthorize("hasRole('ADMIN')")
public class AdminIngredientCategoryRequestController {

    @Autowired
    private IIngredientCategoryRequestService requestService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> searchRequests(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "status", defaultValue = "") String status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "createdAt")
            String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "desc")
            String sortDirection) {

        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {

            return new ResponseEntity<>(
                    Map.of("message", "Invalid page or size. Size must be between 1 and 100."),
                    HttpStatus.BAD_REQUEST
            );
        }

        List<String> allowedSortFields = List.of("id","suggestedCategoryName","requester.username","createdAt","status");

        if (!allowedSortFields.contains(sortBy)) {
            return new ResponseEntity<>(Map.of("message", "Invalid sort field."),HttpStatus.BAD_REQUEST);
        }

        if (!"asc".equalsIgnoreCase(sortDirection) && !"desc".equalsIgnoreCase(sortDirection)) {

            return new ResponseEntity<>(Map.of("message", "Sort direction must be asc or desc."),HttpStatus.BAD_REQUEST);
        }

        IngredientCategoryRequestStatus selectedStatus = null;

        if (!status.isBlank()) {
            try {
                selectedStatus = IngredientCategoryRequestStatus.valueOf(status.strip().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                return new ResponseEntity<>(Map.of("message", "Unknown request status."),HttpStatus.BAD_REQUEST);
            }
        }

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Sort sort = Sort.by(direction, sortBy);

        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by(direction, "id"));
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<IngredientCategoryRequestDto> result =
                requestService.searchRequestsForAdministration(search, selectedStatus, pageable);

        return new ResponseEntity<>(new PageResponseDto<>(result), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getRequest(@PathVariable("id") Long id) {

        Optional<IngredientCategoryRequestDto> request = requestService.findRequestForAdministration(id);

        if (request.isEmpty()) {
            return new ResponseEntity<>(Map.of("message", "Category request not found."), HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(request.get(), HttpStatus.OK);
    }

    
    @PatchMapping(value = "/{id}/approve", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> approveRequest(@PathVariable("id") Long id,@AuthenticationPrincipal User administrator) {

        Optional<IngredientCategoryRequestDto> result = requestService.approveRequest(id, administrator);

        if (result.isEmpty()) {
            return new ResponseEntity<>(Map.of("message", "Category request not found."),HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(result.get(), HttpStatus.OK);
    }

    @PatchMapping(value = "/{id}/reject", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> rejectRequest(@PathVariable("id") Long id, @AuthenticationPrincipal User administrator) {

        Optional<IngredientCategoryRequestDto> result = requestService.rejectRequest(id, administrator);

        if (result.isEmpty()) {
            return new ResponseEntity<>(Map.of("message", "Category request not found."), HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(result.get(), HttpStatus.OK);
    }

    @PatchMapping(value = "/{id}/alternative")
    public ResponseEntity<?> suggestAlternative(
            @PathVariable("id") Long id,
            @Valid @RequestBody SuggestAlternativeCategoryDto dto,
            BindingResult bindingResult,
            @AuthenticationPrincipal User administrator) {

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();

            return new ResponseEntity<>(Map.of("message", message), HttpStatus.BAD_REQUEST);
        }

        Optional<IngredientCategoryRequestDto> result = requestService.suggestAlternative(id, dto, administrator);

        if (result.isEmpty()) {
            return new ResponseEntity<>(Map.of("message", "Category request not found."), HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(result.get(), HttpStatus.OK);
    }
    
    @ExceptionHandler(CategoryRequestConflictException.class)
    public ResponseEntity<Map<String, String>> handleDecisionConflict(CategoryRequestConflictException exception) {

        return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleInvalidParameter(MethodArgumentTypeMismatchException exception) {

        return new ResponseEntity<>(
                Map.of("message", "Invalid value for parameter: " + exception.getName()), HttpStatus.BAD_REQUEST
                );
    }
}