package com.cajkaisinovi.recipes.service.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cajkaisinovi.recipes.domain.IngredientCategory;
import com.cajkaisinovi.recipes.domain.IngredientCategoryRequest;
import com.cajkaisinovi.recipes.domain.IngredientCategoryRequestStatus;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.CreateIngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.SuggestAlternativeCategoryDto;
import com.cajkaisinovi.recipes.exception.CategoryRequestConflictException;
import com.cajkaisinovi.recipes.repository.IngredientCategoryRepository;
import com.cajkaisinovi.recipes.repository.IngredientCategoryRequestRepository;
import com.cajkaisinovi.recipes.service.IIngredientCategoryRequestService;

@Service
public class IngredientCategoryRequestServiceImpl 
		implements IIngredientCategoryRequestService{
	
	@Autowired
    private IngredientCategoryRequestRepository requestRepository;
	
	@Autowired
	private IngredientCategoryRepository ingredientCategoryRepository;

    @Override
    @Transactional
    public IngredientCategoryRequestDto submitRequest(User requester, CreateIngredientCategoryRequestDto dto) {

        String explanation = dto.getExplanation();

        if (explanation != null) {
            explanation = explanation.strip();

            if (explanation.isEmpty()) {
                explanation = null;
            }
        }

        IngredientCategoryRequest request = new IngredientCategoryRequest(
                requester,
                dto.getElementName().strip(),
                dto.getSuggestedCategoryName().strip(),
                explanation
        );

        IngredientCategoryRequest saved = requestRepository.save(request);

        return new IngredientCategoryRequestDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<IngredientCategoryRequestDto> findMyRequest(Long requestId,Long requesterId) {

        return requestRepository
                .findByIdAndRequester_Id(requestId, requesterId)
                .map(IngredientCategoryRequestDto::new);
    }
    
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public Page<IngredientCategoryRequestDto> searchRequestsForAdministration(
            String search,
            IngredientCategoryRequestStatus status,
            Pageable pageable) {

        return requestRepository
                .searchForAdministration(search.strip(), status, pageable)
                .map(IngredientCategoryRequestDto::new);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public Optional<IngredientCategoryRequestDto> findRequestForAdministration(Long requestId) {

        return requestRepository.findById(requestId).map(IngredientCategoryRequestDto::new);
    }
    
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Optional<IngredientCategoryRequestDto> approveRequest(Long requestId, User administrator) {

        Optional<IngredientCategoryRequest> result = requestRepository.findByIdForUpdate(requestId);

        if (result.isEmpty()) {
            return Optional.empty();
        }

        IngredientCategoryRequest request = result.get();

        if (request.getStatus() != IngredientCategoryRequestStatus.PENDING) {
            throw new CategoryRequestConflictException("This category request has already been processed.");
        }

        String categoryName = request.getSuggestedCategoryName().strip();

        if (ingredientCategoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new CategoryRequestConflictException("An ingredient category with this name already exists.");
        }

        IngredientCategory category = new IngredientCategory(categoryName);

        try {
            category = ingredientCategoryRepository.saveAndFlush(category);
        } catch (DataIntegrityViolationException exception) {
            throw new CategoryRequestConflictException(
                    "The category could not be created because it conflicts " + "with existing data."
            );
        }

        request.approve(category, administrator);
        requestRepository.saveAndFlush(request);

        return Optional.of(new IngredientCategoryRequestDto(request));
    }
    
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Optional<IngredientCategoryRequestDto> rejectRequest(Long requestId, User administrator) {

        return requestRepository.findByIdForUpdate(requestId)
                .map(request -> { 
                	request.reject(administrator);
                    requestRepository.saveAndFlush(request);

                    return new IngredientCategoryRequestDto(request);
                });
    }
    
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Optional<IngredientCategoryRequestDto> suggestAlternative(Long requestId, SuggestAlternativeCategoryDto dto,User administrator) {

        Optional<IngredientCategoryRequest> result = requestRepository.findByIdForUpdate(requestId);

        if (result.isEmpty()) {
            return Optional.empty();
        }

        IngredientCategoryRequest request = result.get();

        if (request.getStatus() != IngredientCategoryRequestStatus.PENDING) {
            throw new CategoryRequestConflictException("This category request has already been processed.");
        }

        IngredientCategory category = ingredientCategoryRepository
                .findById(dto.getCategoryId())
                .orElseThrow(() -> new CategoryRequestConflictException(
                        "The selected ingredient category is no longer available. "
                                + "Reload the categories and try again."
                ));

        request.suggestAlternative(category, dto.getComment(), administrator);

        requestRepository.saveAndFlush(request);

        return Optional.of(new IngredientCategoryRequestDto(request));
    }
}
