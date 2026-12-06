package com.cajkaisinovi.recipes.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCommentDto(@NotBlank(message = "Enter a comment.") String text) {
}