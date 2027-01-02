package com.cajkaisinovi.recipes.repository.shopping;

import com.cajkaisinovi.recipes.domain.shopping.ShoppingListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShoppingListItemRepository extends JpaRepository<ShoppingListItem, Long> {

    @Query("""
        SELECT item
        FROM ShoppingListItem item
        JOIN FETCH item.ingredient
        LEFT JOIN FETCH item.unit
        WHERE item.shoppingList.id = :listId
          AND item.shoppingList.owner.id = :ownerId
        ORDER BY item.id ASC
        """)
    List<ShoppingListItem> findItems(
            @Param("listId") Long listId,
            @Param("ownerId") Long ownerId);

    Optional<ShoppingListItem> findByIdAndShoppingList_IdAndShoppingList_Owner_Id(
            Long itemId, Long listId, Long ownerId);

    boolean existsByShoppingList_IdAndPurchasedFalse(Long listId);

    List<ShoppingListItem> findByShoppingList_IdAndPurchasedByAutoArchiveTrue(Long listId);
}
