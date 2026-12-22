package com.cajkaisinovi.recipes.controller.pantry;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.pantry.PantryItemDto;
import com.cajkaisinovi.recipes.dto.pantry.SavePantryItemDto;
import com.cajkaisinovi.recipes.service.pantry.IPantryService;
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
@RequestMapping("/api/pantry")
public class PantryController {

    @Autowired
    private IPantryService pantryService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PantryItemDto>> getInventory(
            @AuthenticationPrincipal User user) {
        List<PantryItemDto> inventory = pantryService.findInventory(user);
        return new ResponseEntity<>(inventory, HttpStatus.OK);
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> addItem(
            @Valid @RequestBody SavePantryItemDto dto,
            @AuthenticationPrincipal User user) {
        try {
            PantryItemDto created = pantryService.addItem(user, dto);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateItem(
            @PathVariable("id") Long id,
            @Valid @RequestBody SavePantryItemDto dto,
            @AuthenticationPrincipal User user) {
        try {
            PantryItemDto updated = pantryService.updateItem(id, user, dto);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal User user) {
        try {
            pantryService.deleteItem(id, user);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (NoSuchElementException exception) {
            return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.NOT_FOUND);
        }
    }
}