package com.cajkaisinovi.recipes.service.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cajkaisinovi.recipes.domain.IngredientCategoryRequest;
import com.cajkaisinovi.recipes.domain.IngredientCategoryRequestStatus;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.CreateIngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.dto.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.repository.IngredientCategoryRequestRepository;
import com.cajkaisinovi.recipes.service.IIngredientCategoryRequestService;

@Service
public class IngredientCategoryRequestServiceImpl 
		implements IIngredientCategoryRequestService{
	
	@Autowired
    private IngredientCategoryRequestRepository requestRepository;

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
}
