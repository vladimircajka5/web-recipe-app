package com.cajkaisinovi.recipes.service.pantry;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.pantry.PantryItemDto;
import com.cajkaisinovi.recipes.dto.pantry.SavePantryItemDto;

import java.util.List;

public interface IPantryService {

    List<PantryItemDto> findInventory(User owner);

    PantryItemDto addItem(User owner, SavePantryItemDto dto);

    PantryItemDto updateItem(Long itemId, User owner, SavePantryItemDto dto);

    void deleteItem(Long itemId, User owner);
}