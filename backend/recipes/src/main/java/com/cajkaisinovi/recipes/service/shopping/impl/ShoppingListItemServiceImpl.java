package com.cajkaisinovi.recipes.service.shopping.impl;

import com.cajkaisinovi.recipes.domain.Ingredient;
import com.cajkaisinovi.recipes.domain.MeasurementUnit;
import com.cajkaisinovi.recipes.domain.shopping.ShoppingList;
import com.cajkaisinovi.recipes.domain.shopping.ShoppingListItem;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.shopping.CreateShoppingListItemDto;
import com.cajkaisinovi.recipes.dto.shopping.ShoppingListItemDto;
import com.cajkaisinovi.recipes.dto.shopping.UpdateShoppingListItemDto;
import com.cajkaisinovi.recipes.repository.IngredientRepository;
import com.cajkaisinovi.recipes.repository.MeasurementUnitRepository;
import com.cajkaisinovi.recipes.repository.shopping.ShoppingListItemRepository;
import com.cajkaisinovi.recipes.repository.shopping.ShoppingListRepository;
import com.cajkaisinovi.recipes.service.shopping.IShoppingListItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ShoppingListItemServiceImpl implements IShoppingListItemService {

    @Autowired
    private ShoppingListRepository shoppingListRepository;

    @Autowired
    private ShoppingListItemRepository shoppingListItemRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private MeasurementUnitRepository measurementUnitRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ShoppingListItemDto> findItems(Long listId, User owner) {
        findOwnedList(listId, owner.getId());

        return shoppingListItemRepository.findItems(listId, owner.getId())
                .stream()
                .map(ShoppingListItemDto::new)
                .toList();
    }

    @Override
    @Transactional
    public ShoppingListItemDto addItem(Long listId, User owner, CreateShoppingListItemDto dto) {
        ShoppingList list = findOwnedList(listId, owner.getId());
        validateQuantity(dto.quantity());

        Ingredient ingredient = ingredientRepository.findById(dto.ingredientId())
                .orElseThrow(() -> new NoSuchElementException("Ingredient not found."));
        MeasurementUnit unit = findUnit(dto.unitId());

        ShoppingListItem item = new ShoppingListItem(list, ingredient, dto.quantity(), unit);
        return new ShoppingListItemDto(shoppingListItemRepository.save(item));
    }

    @Override
    @Transactional
    public ShoppingListItemDto updateItem(Long listId, Long itemId, User owner, UpdateShoppingListItemDto dto) {
        ShoppingListItem item = findOwnedItem(listId, itemId, owner.getId());
        validateQuantity(dto.quantity());

        item.updateAmount(dto.quantity(), findUnit(dto.unitId()));
        return new ShoppingListItemDto(item);
    }

    @Override
    @Transactional
    public void deleteItem(Long listId, Long itemId, User owner) {
        ShoppingListItem item = findOwnedItem(listId, itemId, owner.getId());
        shoppingListItemRepository.delete(item);
    }

    @Override
    @Transactional
    public ShoppingListItemDto updatePurchased(Long listId, Long itemId, User owner, boolean purchased) {
        ShoppingListItem item = findOwnedItem(listId, itemId, owner.getId());
        item.setPurchased(purchased);
        return new ShoppingListItemDto(item);
    }

    @Override
    @Transactional
    public List<ShoppingListItemDto> markAllPurchased(Long listId, User owner) {
        Long ownerId = owner.getId();
        findOwnedList(listId, ownerId);

        List<ShoppingListItem> items = shoppingListItemRepository.findItems(listId, ownerId);
        for (ShoppingListItem item : items) {
            item.setPurchased(true);
        }

        return items.stream()
                .map(ShoppingListItemDto::new)
                .toList();
    }

    private ShoppingList findOwnedList(Long listId, Long ownerId) {
        return shoppingListRepository.findByIdAndOwner_Id(listId, ownerId)
                .orElseThrow(() -> new NoSuchElementException("Shopping list not found."));
    }

    private ShoppingListItem findOwnedItem(Long listId, Long itemId, Long ownerId) {
        return shoppingListItemRepository.findByIdAndShoppingList_IdAndShoppingList_Owner_Id(itemId, listId, ownerId)
                .orElseThrow(() -> new NoSuchElementException("Shopping list item not found."));
    }

    private MeasurementUnit findUnit(Long unitId) {
        return measurementUnitRepository.findById(unitId)
                .orElseThrow(() -> new NoSuchElementException("Measurement unit not found."));
    }

    private void validateQuantity(Double quantity) {
        if (quantity == null || !Double.isFinite(quantity) || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be a finite number greater than zero.");
        }
    }
}