package com.cajkaisinovi.recipes.service.shopping;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.shopping.CreateShoppingListItemDto;
import com.cajkaisinovi.recipes.dto.shopping.ShoppingListItemDto;
import com.cajkaisinovi.recipes.dto.shopping.UpdateShoppingListItemDto;

import java.util.List;

public interface IShoppingListItemService {

    List<ShoppingListItemDto> findItems(Long listId, User owner);

    ShoppingListItemDto addItem(Long listId, User owner, CreateShoppingListItemDto dto);

    ShoppingListItemDto updateItem(
            Long listId, Long itemId, User owner, UpdateShoppingListItemDto dto);

    void deleteItem(Long listId, Long itemId, User owner);

    ShoppingListItemDto updatePurchased(Long listId, Long itemId, User owner, boolean purchased);

    List<ShoppingListItemDto> markAllPurchased(Long listId, User owner);
}