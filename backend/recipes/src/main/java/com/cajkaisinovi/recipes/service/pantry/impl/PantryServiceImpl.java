package com.cajkaisinovi.recipes.service.pantry.impl;

import com.cajkaisinovi.recipes.domain.Ingredient;
import com.cajkaisinovi.recipes.domain.MeasurementUnit;
import com.cajkaisinovi.recipes.domain.PantryItem;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.pantry.PantryItemDto;
import com.cajkaisinovi.recipes.dto.pantry.SavePantryItemDto;
import com.cajkaisinovi.recipes.repository.IngredientRepository;
import com.cajkaisinovi.recipes.repository.MeasurementUnitRepository;
import com.cajkaisinovi.recipes.repository.pantry.PantryItemRepository;
import com.cajkaisinovi.recipes.service.pantry.IPantryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PantryServiceImpl implements IPantryService {

    @Autowired
    private PantryItemRepository pantryItemRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private MeasurementUnitRepository measurementUnitRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PantryItemDto> findInventory(User owner) {
        return pantryItemRepository.findInventory(owner.getId())
                .stream()
                .map(PantryItemDto::new)
                .toList();
    }

    @Override
    @Transactional
    public PantryItemDto addItem(User owner, SavePantryItemDto dto) {
        PantryItem item = new PantryItem(
                owner,
                findIngredient(dto.ingredientId()),
                dto.brand(),
                dto.quantity(),
                findUnit(dto.unitId()),
                dto.expirationDate()
        );

        return new PantryItemDto(pantryItemRepository.save(item));
    }

    @Override
    @Transactional
    public PantryItemDto updateItem(Long itemId, User owner, SavePantryItemDto dto) {
        PantryItem item = findOwnedItem(itemId, owner.getId());

        item.update(
                findIngredient(dto.ingredientId()),
                dto.brand(),
                dto.quantity(),
                findUnit(dto.unitId()),
                dto.expirationDate()
        );

        return new PantryItemDto(item);
    }

    @Override
    @Transactional
    public void deleteItem(Long itemId, User owner) {
        PantryItem item = findOwnedItem(itemId, owner.getId());
        pantryItemRepository.delete(item);
    }

    private PantryItem findOwnedItem(Long itemId, Long ownerId) {
        return pantryItemRepository.findByIdAndOwner_Id(itemId, ownerId)
                .orElseThrow(() -> new NoSuchElementException("Pantry item not found."));
    }

    private Ingredient findIngredient(Long ingredientId) {
        return ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new NoSuchElementException("Ingredient not found."));
    }

    private MeasurementUnit findUnit(Long unitId) {
        if (unitId == null) {
            return null;
        }

        return measurementUnitRepository.findById(unitId)
                .orElseThrow(() -> new NoSuchElementException("Measurement unit not found."));
    }
}