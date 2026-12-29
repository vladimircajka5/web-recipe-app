package com.cajkaisinovi.recipes.controller.classification;

import java.util.List;
import java.util.Locale;
import java.util.Map;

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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.cajkaisinovi.recipes.domain.IngredientCategoryRequestStatus;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.classification.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.classification.SuggestAlternativeCategoryDto;
import com.cajkaisinovi.recipes.exception.CategoryRequestConflictException;
import com.cajkaisinovi.recipes.service.classification.IIngredientCategoryRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/ingredient-category-requests")
@PreAuthorize("hasRole('ADMIN')")
public class AdminIngredientCategoryRequestController {

    private static final List<String> ALLOWED_SORT_FIELDS = List.of(
            "id", "suggestedCategoryName", "requester.username", "createdAt", "status"
    );

    @Autowired
    private IIngredientCategoryRequestService requestService;


    // ===== Request retrieval =====

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> searchRequests(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "status", defaultValue = "") String status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "desc") String sortDirection) {

        if (CategoryRequestResponses.invalidPagination(page, size, 100)) {
            return CategoryRequestResponses.badRequest("Invalid page or size. Size must be between 1 and 100.");
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            return CategoryRequestResponses.badRequest("Invalid sort field.");
        }

        if (!"asc".equalsIgnoreCase(sortDirection) && !"desc".equalsIgnoreCase(sortDirection)) {
            return CategoryRequestResponses.badRequest("Sort direction must be asc or desc.");
        }

        IngredientCategoryRequestStatus selectedStatus;

        try {
            selectedStatus = parseStatus(status);
        } catch (IllegalArgumentException exception) {
            return CategoryRequestResponses.badRequest("Unknown request status.");
        }

        Pageable pageable = createPageable(page, size, sortBy, sortDirection);

        Page<IngredientCategoryRequestDto> result =
                requestService.searchRequestsForAdministration(search, selectedStatus, pageable);

        return ResponseEntity.ok(new PageResponseDto<>(result));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getRequest(@PathVariable("id") Long id) {

        return CategoryRequestResponses.fromRequest(
                requestService.findRequestForAdministration(id).orElse(null)
        );
    }


// ===== Request decisions =====

    @PatchMapping(value = "/{id}/approve", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> approveRequest(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal User administrator) {

        return CategoryRequestResponses.fromRequest(
                requestService.approveRequest(id, administrator).orElse(null)
        );
    }

    @PatchMapping(value = "/{id}/reject", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> rejectRequest(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal User administrator) {

        return CategoryRequestResponses.fromRequest(
                requestService.rejectRequest(id, administrator).orElse(null)
        );
    }

    @PatchMapping(
            value = "/{id}/alternative",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> suggestAlternative(
            @PathVariable("id") Long id,
            @Valid @RequestBody SuggestAlternativeCategoryDto dto,
            BindingResult bindingResult,
            @AuthenticationPrincipal User administrator) {

        if (bindingResult.hasErrors()) {
            return CategoryRequestResponses.validationError(bindingResult);
        }

        return CategoryRequestResponses.fromRequest(
                requestService.suggestAlternative(id, dto, administrator).orElse(null)
        );
    }


    // ===== Request helpers =====

    private IngredientCategoryRequestStatus parseStatus(String status) {

        if (status.isBlank()) {
            return null;
        }

        return IngredientCategoryRequestStatus.valueOf(
                status.strip().toUpperCase(Locale.ROOT)
        );
    }

    private Pageable createPageable(int page, int size, String sortBy, String sortDirection) {

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Sort sort = Sort.by(direction, sortBy);

        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by(direction, "id"));
        }
        return PageRequest.of(page, size, sort);
    }


    // ===== Exception handling =====

    @ExceptionHandler(CategoryRequestConflictException.class)
    public ResponseEntity<Map<String, String>> handleDecisionConflict(CategoryRequestConflictException exception) {

        return new ResponseEntity<>(
                Map.of("message", exception.getMessage()),
                HttpStatus.CONFLICT
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleInvalidParameter(MethodArgumentTypeMismatchException exception) {

        return CategoryRequestResponses.badRequest("Invalid value for parameter: " + exception.getName());
    }
}