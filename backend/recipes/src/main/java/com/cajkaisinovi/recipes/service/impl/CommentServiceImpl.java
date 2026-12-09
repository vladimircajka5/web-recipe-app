package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.Comment;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.CommentDto;
import com.cajkaisinovi.recipes.repository.CommentRepository;
import com.cajkaisinovi.recipes.repository.RecipeRepository;
import com.cajkaisinovi.recipes.service.ICommentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CommentServiceImpl implements ICommentService {
	
	@Autowired
    private CommentRepository commentRepository;
	
	@Autowired
    private RecipeRepository recipeRepository;

    @Override
    public Optional<List<CommentDto>> findRecipeComments(long recipeId) {
        if (!recipeRepository.existsByIdAndRemovedAtIsNull(recipeId)) {
            return Optional.empty();
        }

        List<CommentDto> comments = commentRepository
                .findByRecipe_IdOrderByCreatedAtDescIdDesc(recipeId)
                .stream()
                .map(CommentDto::new)
                .toList();

        return Optional.of(comments);
    }

    @Override
    public Optional<CommentDto> createComment(long recipeId, User author, String text) {
        return recipeRepository.findByIdAndRemovedAtIsNull(recipeId)
                .map(recipe -> {
                    Comment comment = new Comment(recipe, author, text.strip());
                    return new CommentDto(commentRepository.save(comment));
                });
    }
}