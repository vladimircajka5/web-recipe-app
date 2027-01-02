package com.cajkaisinovi.recipes.dto.shopping;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record UndoShoppingListArchiveDto(@NotNull Instant archivedAt) {
}
