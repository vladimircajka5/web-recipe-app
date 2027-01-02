package com.cajkaisinovi.recipes.service.shopping;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.shopping.SaveShoppingListDto;
import com.cajkaisinovi.recipes.dto.shopping.ShoppingListDto;

import java.time.Instant;
import java.util.List;

public interface IShoppingListService {

    List<ShoppingListDto> findLists(User owner);

    ShoppingListDto findList(Long listId, User owner);

    ShoppingListDto createList(User owner, SaveShoppingListDto dto);

    ShoppingListDto updateList(Long listId, User owner, SaveShoppingListDto dto);

    ShoppingListDto archiveList(Long listId, User owner);

    ShoppingListDto undoArchive(Long listId, User owner, Instant archivedAt);
}
