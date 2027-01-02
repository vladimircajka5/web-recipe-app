package com.cajkaisinovi.recipes.service.shopping.impl;

import com.cajkaisinovi.recipes.domain.shopping.ShoppingList;
import com.cajkaisinovi.recipes.domain.shopping.ShoppingListItem;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.shopping.SaveShoppingListDto;
import com.cajkaisinovi.recipes.dto.shopping.ShoppingListDto;
import com.cajkaisinovi.recipes.repository.shopping.ShoppingListItemRepository;
import com.cajkaisinovi.recipes.repository.shopping.ShoppingListRepository;
import com.cajkaisinovi.recipes.service.shopping.IShoppingListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ShoppingListServiceImpl implements IShoppingListService {

    @Autowired
    private ShoppingListRepository shoppingListRepository;

    @Autowired
    private ShoppingListItemRepository shoppingListItemRepository;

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
        list.setPermanentlyActive(Boolean.TRUE.equals(dto.permanentlyActive()));
        return new ShoppingListDto(shoppingListRepository.save(list));
    }

    @Override
    @Transactional
    public ShoppingListDto updateList(Long listId, User owner, SaveShoppingListDto dto) {
        ShoppingList list = lockOwnedList(listId, owner);
        if (list.getArchivedAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This shopping list is archived.");
        }
        validateSchedule(dto);
        list.updateDetails(dto.name().strip(), dto.plannedShoppingAt(), dto.plannedShoppingZone());
        if (dto.permanentlyActive() != null) {
            list.setPermanentlyActive(dto.permanentlyActive());
        }
        return new ShoppingListDto(list);
    }

    @Override
    @Transactional
    public ShoppingListDto archiveList(Long listId, User owner) {
        ShoppingList list = lockOwnedList(listId, owner);
        list.archive(Instant.now());
        return new ShoppingListDto(list);
    }

    @Override
    @Transactional
    public ShoppingListDto undoArchive(Long listId, User owner, Instant archivedAt) {
        ShoppingList list = lockOwnedList(listId, owner);
        if (!archivedAt.equals(list.getArchivedAt())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This archive has already changed.");
        }

        List<ShoppingListItem> items = shoppingListItemRepository
                .findByShoppingList_IdAndPurchasedByAutoArchiveTrue(listId);
        items.forEach(ShoppingListItem::undoAutoArchivePurchase);
        list.reopen();
        return new ShoppingListDto(list);
    }

    private ShoppingList lockOwnedList(Long listId, User owner) {
        return shoppingListRepository.findForUpdateByIdAndOwner_Id(listId, owner.getId())
                .orElseThrow(() -> new NoSuchElementException("Shopping list not found."));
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
