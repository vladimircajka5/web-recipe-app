package com.cajkaisinovi.recipes.repository.shopping;

import com.cajkaisinovi.recipes.domain.shopping.ShoppingList;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {

    List<ShoppingList> findByOwner_IdOrderByCreatedAtDescIdDesc(Long ownerId);

    Optional<ShoppingList> findByIdAndOwner_Id(Long id, Long ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ShoppingList> findForUpdateByIdAndOwner_Id(Long id, Long ownerId);

    @Query("""
    SELECT shoppingList.id
    FROM ShoppingList shoppingList
    WHERE shoppingList.plannedShoppingAt >= :earliest
      AND shoppingList.plannedShoppingAt <= :now
      AND shoppingList.plannedShoppingZone IS NOT NULL
      AND shoppingList.archivedAt IS NULL
    ORDER BY shoppingList.plannedShoppingAt ASC, shoppingList.id ASC
    """)
    List<Long> findDueReminderIds(@Param("earliest") Instant earliest, @Param("now") Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT shoppingList
    FROM ShoppingList shoppingList
    WHERE shoppingList.id = :id
    """)
    Optional<ShoppingList> findByIdForReminder(@Param("id") Long id);
}
