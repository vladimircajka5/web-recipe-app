package com.cajkaisinovi.recipes.controller.shopping;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.shopping.CreateShoppingListItemDto;
import com.cajkaisinovi.recipes.dto.shopping.PurchasedShoppingListItemDto;
import com.cajkaisinovi.recipes.dto.shopping.ShoppingListItemDto;
import com.cajkaisinovi.recipes.dto.shopping.UpdateShoppingListItemDto;
import com.cajkaisinovi.recipes.service.shopping.IShoppingListItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/shopping-lists/{listId}/items")
public class ShoppingListItemController {

    @Autowired
    private IShoppingListItemService shoppingListItemService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getItems(@PathVariable("listId") Long listId, @AuthenticationPrincipal User user) {
        try {
            List<ShoppingListItemDto> items = shoppingListItemService.findItems(listId, user);
            return new ResponseEntity<>(items, HttpStatus.OK);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addItem(
            @PathVariable("listId") Long listId,
            @Valid @RequestBody CreateShoppingListItemDto dto,
            @AuthenticationPrincipal User user) {
        try {
            ShoppingListItemDto created = shoppingListItemService.addItem(listId, user, dto);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping(value = "/{itemId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateItem(
            @PathVariable("listId") Long listId,
            @PathVariable("itemId") Long itemId,
            @Valid @RequestBody UpdateShoppingListItemDto dto,
            @AuthenticationPrincipal User user) {
        try {
            ShoppingListItemDto updated = shoppingListItemService.updateItem(listId, itemId, user, dto);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<?> deleteItem(
            @PathVariable("listId") Long listId,
            @PathVariable("itemId") Long itemId,
            @AuthenticationPrincipal User user) {
        try {
            shoppingListItemService.deleteItem(listId, itemId, user);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(
            value = "/{itemId}/purchased",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updatePurchased(
            @PathVariable("listId") Long listId,
            @PathVariable("itemId") Long itemId,
            @Valid @RequestBody PurchasedShoppingListItemDto dto,
            @AuthenticationPrincipal User user) {
        try {
            ShoppingListItemDto updated = shoppingListItemService.updatePurchased(listId, itemId, user, dto.purchased());
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/purchased", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> markAllPurchased(@PathVariable("listId") Long listId, @AuthenticationPrincipal User user) {
        try {
            List<ShoppingListItemDto> items = shoppingListItemService.markAllPurchased(listId, user);
            return new ResponseEntity<>(items, HttpStatus.OK);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }
}