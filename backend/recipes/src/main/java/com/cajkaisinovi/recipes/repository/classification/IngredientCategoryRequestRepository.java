package com.cajkaisinovi.recipes.repository.classification;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cajkaisinovi.recipes.domain.IngredientCategoryRequest;
import com.cajkaisinovi.recipes.domain.IngredientCategoryRequestStatus;

import jakarta.persistence.LockModeType;

public interface IngredientCategoryRequestRepository 
		extends JpaRepository<IngredientCategoryRequest, Long>{
	
	@EntityGraph(attributePaths = {"requester", "createdCategory", "decidedBy", "alternativeCategory"})
	Optional<IngredientCategoryRequest> findByIdAndRequester_Id(Long id, Long requesterId);
	
	@Override
	@EntityGraph(attributePaths = {"requester", "createdCategory", "decidedBy", "alternativeCategory"})
	Optional<IngredientCategoryRequest> findById(Long id);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
	        SELECT categoryRequest
	        FROM IngredientCategoryRequest categoryRequest
	        WHERE categoryRequest.id = :id
	        """)
	Optional<IngredientCategoryRequest> findByIdForUpdate(@Param("id") Long id);
	
	
	@EntityGraph(attributePaths = {"requester", "createdCategory", "decidedBy", "alternativeCategory"})
    @Query("""
            SELECT categoryRequest
            FROM IngredientCategoryRequest categoryRequest
            WHERE (
                :search = ''
                OR LOWER(categoryRequest.suggestedCategoryName)
                    LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(categoryRequest.elementName)
                    LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(categoryRequest.requester.username)
                    LIKE LOWER(CONCAT('%', :search, '%'))
            )
            AND (
                :status IS NULL
                OR categoryRequest.status = :status
            )
            """)
    Page<IngredientCategoryRequest> searchForAdministration(
            @Param("search") String search,
            @Param("status") IngredientCategoryRequestStatus status,
            Pageable pageable);

	@EntityGraph(attributePaths = {"requester", "createdCategory", "decidedBy", "alternativeCategory"})
	Page<IngredientCategoryRequest> findByRequester_Id(Long requesterId, Pageable pageable);
}
