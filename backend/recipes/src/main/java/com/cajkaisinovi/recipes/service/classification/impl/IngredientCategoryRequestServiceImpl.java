package com.cajkaisinovi.recipes.service.classification.impl;

import java.util.Optional;
import java.util.function.Consumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cajkaisinovi.recipes.domain.IngredientCategoryRequest;
import com.cajkaisinovi.recipes.domain.IngredientCategoryRequestStatus;
import com.cajkaisinovi.recipes.domain.classification.IngredientCategory;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.classification.CreateIngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.classification.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.classification.SuggestAlternativeCategoryDto;
import com.cajkaisinovi.recipes.event.CategoryRequestDecisionEvent;
import com.cajkaisinovi.recipes.event.CategoryRequestSubmittedEvent;
import com.cajkaisinovi.recipes.exception.CategoryRequestConflictException;
import com.cajkaisinovi.recipes.repository.classification.IngredientCategoryRequestRepository;
import com.cajkaisinovi.recipes.repository.classification.IngredientCategoryRepository;
import com.cajkaisinovi.recipes.service.classification.IIngredientCategoryRequestService;

@Service
public class IngredientCategoryRequestServiceImpl implements IIngredientCategoryRequestService {

    @Autowired
    private IngredientCategoryRequestRepository requestRepository;

    @Autowired
    private IngredientCategoryRepository ingredientCategoryRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;


    // ===== User requests =====

    @Override
    @Transactional
    public IngredientCategoryRequestDto submitRequest(User requester, CreateIngredientCategoryRequestDto dto) {

        String explanation = dto.getExplanation();

        IngredientCategoryRequest request = new IngredientCategoryRequest(
                requester,
                dto.getElementName().strip(),
                dto.getSuggestedCategoryName().strip(),
                explanation == null || explanation.isBlank() ? null : explanation.strip()
        );

        IngredientCategoryRequest saved = requestRepository.save(request);
        IngredientCategoryRequestDto response = new IngredientCategoryRequestDto(saved);

        eventPublisher.publishEvent(new CategoryRequestSubmittedEvent(response));

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IngredientCategoryRequestDto> findMyRequests(Long requesterId, Pageable pageable) {

        return requestRepository.findByRequester_Id(requesterId, pageable).map(IngredientCategoryRequestDto::new);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<IngredientCategoryRequestDto> findMyRequest(Long requestId, Long requesterId) {

        return requestRepository.findByIdAndRequester_Id(requestId, requesterId)
                .map(IngredientCategoryRequestDto::new);
    }


    // ===== Administration =====

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public Page<IngredientCategoryRequestDto> searchRequestsForAdministration(
            String search,
            IngredientCategoryRequestStatus status,
            Pageable pageable) {

        return requestRepository.searchForAdministration(search.strip(), status, pageable)
                .map(IngredientCategoryRequestDto::new);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public Optional<IngredientCategoryRequestDto> findRequestForAdministration(Long requestId) {

        return requestRepository.findById(requestId).map(IngredientCategoryRequestDto::new);
    }


    // ===== Request decisions =====

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Optional<IngredientCategoryRequestDto> approveRequest(Long requestId, User administrator) {

        return processDecision(requestId, request -> {
            IngredientCategory category = createCategory(request.getSuggestedCategoryName().strip());
            request.approve(category, administrator);
        });
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Optional<IngredientCategoryRequestDto> rejectRequest(Long requestId, User administrator) {

        return processDecision(requestId, request -> request.reject(administrator)
        );
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Optional<IngredientCategoryRequestDto> suggestAlternative(
            Long requestId,
            SuggestAlternativeCategoryDto dto,
            User administrator) {

        return processDecision(requestId, request -> {
            IngredientCategory category = ingredientCategoryRepository
                    .findById(dto.getCategoryId())
                    .orElseThrow(() -> new CategoryRequestConflictException(
                            "The selected ingredient category is no longer available. "
                                    + "Reload the categories and try again."
                    ));

            request.suggestAlternative(category, dto.getComment(), administrator);
        });
    }


    // ===== Request helpers =====

    private Optional<IngredientCategoryRequestDto> processDecision(Long requestId, Consumer<IngredientCategoryRequest> decision) {

        return requestRepository.findByIdForUpdate(requestId)
                .map(request -> {

                    if (request.getStatus() != IngredientCategoryRequestStatus.PENDING) {
                        throw new CategoryRequestConflictException("This category request has already been processed.");
                    }

                    decision.accept(request);

                    IngredientCategoryRequest saved = requestRepository.saveAndFlush(request);
                    IngredientCategoryRequestDto response = new IngredientCategoryRequestDto(saved);

                    eventPublisher.publishEvent(new CategoryRequestDecisionEvent(response));

                    return response;
                });
    }

    private IngredientCategory createCategory(String categoryName) {

        if (ingredientCategoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new CategoryRequestConflictException("An ingredient category with this name already exists.");
        }

        try {
            return ingredientCategoryRepository.saveAndFlush(
                    new IngredientCategory(categoryName)
            );
        } catch (DataIntegrityViolationException exception) {
            throw new CategoryRequestConflictException(
                    "The category could not be created because it conflicts with existing data."
            );
        }
    }
}