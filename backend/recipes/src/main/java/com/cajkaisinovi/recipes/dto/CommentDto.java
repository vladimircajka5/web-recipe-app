package com.cajkaisinovi.recipes.dto;

import com.cajkaisinovi.recipes.domain.Comment;

import java.time.LocalDateTime;

public record CommentDto(
        Long id,
        Long authorId,
        String authorUsername,
        String text,
        LocalDateTime createdAt,
        Long parentId
) {
    public CommentDto(Comment comment) {
        this(
                comment.getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getUsername(),
                comment.getText(),
                comment.getCreatedAt(),
                comment.getParent() == null ? null : comment.getParent().getId()
        );
    }
}