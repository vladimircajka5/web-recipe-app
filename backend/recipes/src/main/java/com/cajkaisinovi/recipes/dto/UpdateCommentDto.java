package com.cajkaisinovi.recipes.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record UpdateCommentDto(
        @NotBlank(message = "Enter a comment.") String text,
        List<@NotBlank String> removedPhotoIds
) {
}