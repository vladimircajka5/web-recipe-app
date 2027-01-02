package com.cajkaisinovi.recipes.controller.shopping;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.shopping.SaveShoppingListDto;
import com.cajkaisinovi.recipes.dto.shopping.ShoppingListDto;
import com.cajkaisinovi.recipes.dto.shopping.UndoShoppingListArchiveDto;
import com.cajkaisinovi.recipes.service.shopping.IShoppingListService;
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
@RequestMapping("/api/shopping-lists")
public class ShoppingListController {

    @Autowired
    private IShoppingListService shoppingListService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ShoppingListDto>> getLists(
            @AuthenticationPrincipal User user) {
        List<ShoppingListDto> lists = shoppingListService.findLists(user);
        return new ResponseEntity<>(lists, HttpStatus.OK);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getList(@PathVariable("id") Long id, @AuthenticationPrincipal User user) {
        try {
            ShoppingListDto list = shoppingListService.findList(id, user);
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> createList(@Valid @RequestBody SaveShoppingListDto dto, @AuthenticationPrincipal User user) {
        try {
            ShoppingListDto created = shoppingListService.createList(user, dto);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (IllegalArgumentException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateList(@PathVariable("id") Long id, @Valid @RequestBody SaveShoppingListDto dto, @AuthenticationPrincipal User user) {
        try {
            ShoppingListDto updated = shoppingListService.updateList(id, user, dto);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping(value = "/{id}/archive", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> archiveList(@PathVariable("id") Long id, @AuthenticationPrincipal User user) {
        try {
            return new ResponseEntity<>(shoppingListService.archiveList(id, user), HttpStatus.OK);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/{id}/archive/undo", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> undoArchive(
            @PathVariable("id") Long id,
            @Valid @RequestBody UndoShoppingListArchiveDto dto,
            @AuthenticationPrincipal User user) {
        try {
            return new ResponseEntity<>(shoppingListService.undoArchive(id, user, dto.archivedAt()), HttpStatus.OK);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }
}
