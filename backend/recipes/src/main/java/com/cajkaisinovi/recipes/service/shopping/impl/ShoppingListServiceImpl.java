package com.cajkaisinovi.recipes.service.shopping.impl;

import com.cajkaisinovi.recipes.domain.shopping.ShoppingList;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.shopping.SaveShoppingListDto;
import com.cajkaisinovi.recipes.dto.shopping.ShoppingListDto;
import com.cajkaisinovi.recipes.repository.shopping.ShoppingListRepository;
import com.cajkaisinovi.recipes.service.shopping.IShoppingListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ShoppingListServiceImpl implements IShoppingListService {

    @Autowired
    private ShoppingListRepository shoppingListRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ShoppingListDto> findLists(User owner) {
        return shoppingListRepository.findByOwner_IdOrderByCreatedAtDescIdDesc(owner.getId())
                .stream()
                .map(ShoppingListDto::new)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ShoppingListDto findList(Long listId, User owner) {
        return new ShoppingListDto(findOwnedList(listId, owner));
    }

    @Override
    @Transactional
    public ShoppingListDto createList(User owner, SaveShoppingListDto dto) {
        validateSchedule(dto);
        ShoppingList list = new ShoppingList(owner, dto.name().strip(), dto.plannedShoppingAt(), dto.plannedShoppingZone());
        return new ShoppingListDto(shoppingListRepository.save(list));
    }

    @Override
    @Transactional
    public ShoppingListDto updateList(Long listId, User owner, SaveShoppingListDto dto) {
        ShoppingList list = findOwnedList(listId, owner);
        validateSchedule(dto);
        list.updateDetails(dto.name().strip(), dto.plannedShoppingAt(), dto.plannedShoppingZone());
        return new ShoppingListDto(list);
    }

    private ShoppingList findOwnedList(Long listId, User owner) {
        return shoppingListRepository.findByIdAndOwner_Id(listId, owner.getId())
                .orElseThrow(() -> new NoSuchElementException("Shopping list not found."));
    }

    private void validateSchedule(SaveShoppingListDto dto) {
        String zone = dto.plannedShoppingZone();
        if ((dto.plannedShoppingAt() == null) != (zone == null)) {
            throw new IllegalArgumentException("Provide both a planned shopping time and a time zone.");
        }

        if (zone != null) {
            try {
                ZoneId.of(zone);
            } catch (DateTimeException exception) {
                throw new IllegalArgumentException("Invalid shopping time zone.", exception);
            }
        }
    }
}