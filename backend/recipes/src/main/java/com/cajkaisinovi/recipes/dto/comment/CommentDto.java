package com.cajkaisinovi.recipes.dto.comment;

import com.cajkaisinovi.recipes.domain.Comment;

import java.time.LocalDateTime;
import java.util.List;

public record CommentDto(
        Long id,
        Long authorId,
        String authorUsername,
        String text,
        LocalDateTime createdAt,
        Long parentId,
        List<String> photoIds
) {
    public CommentDto(Comment comment) {
        this(
                comment.getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getUsername(),
                comment.getText(),
                comment.getCreatedAt(),
                comment.getParent() == null ? null : comment.getParent().getId(),
                List.copyOf(comment.getPhotoIds())
        );
    }
}