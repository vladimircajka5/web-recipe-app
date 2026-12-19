package com.cajkaisinovi.recipes.dto.comment;

import jakarta.validation.constraints.NotBlank;

public record CreateCommentDto(@NotBlank(message = "Enter a comment.") String text) {
}