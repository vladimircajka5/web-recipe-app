package com.cajkaisinovi.recipes.repository.shopping;

import com.cajkaisinovi.recipes.domain.shopping.ShoppingList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {

    List<ShoppingList> findByOwner_IdOrderByCreatedAtDescIdDesc(Long ownerId);

    Optional<ShoppingList> findByIdAndOwner_Id(Long id, Long ownerId);
}