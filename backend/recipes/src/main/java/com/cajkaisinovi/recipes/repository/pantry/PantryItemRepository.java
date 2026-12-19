package com.cajkaisinovi.recipes.repository.pantry;

import com.cajkaisinovi.recipes.domain.PantryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PantryItemRepository extends JpaRepository<PantryItem, Long> {

    @Query("""
        SELECT item
        FROM PantryItem item
        JOIN FETCH item.ingredient
        LEFT JOIN FETCH item.unit
        WHERE item.owner.id = :ownerId
        ORDER BY item.id DESC
        """)
    List<PantryItem> findInventory(@Param("ownerId") Long ownerId);

    Optional<PantryItem> findByIdAndOwner_Id(Long id, Long ownerId);
}