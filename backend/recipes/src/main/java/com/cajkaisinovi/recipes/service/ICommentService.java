package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.CommentDto;

import java.util.List;
import java.util.Optional;

public interface ICommentService {

    Optional<List<CommentDto>> findRecipeComments(long recipeId);

    Optional<CommentDto> createComment(long recipeId, User author, String text);
}