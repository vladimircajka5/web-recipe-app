package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.Comment;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.CommentDto;
import com.cajkaisinovi.recipes.repository.CommentRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.service.ICommentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CommentServiceImpl implements ICommentService {
	
	@Autowired
    private CommentRepository commentRepository;
	
	@Autowired
    private RecipeRepository recipeRepository;

    @Override
    public Optional<List<CommentDto>> findRecipeComments(
            Long recipeId, Sort.Direction direction) {
        if (!recipeRepository.existsById(recipeId)) {
            return Optional.empty();
        }

        Sort sort = Sort.by(direction, "createdAt", "id");
        List<CommentDto> comments = commentRepository.findByRecipeId(recipeId, sort)
                .stream()
                .map(CommentDto::new)
                .toList();

        return Optional.of(comments);
    }

    @Override
    public Optional<CommentDto> createComment(Long recipeId, User author, String text) {
        return recipeRepository.findById(recipeId)
                .map(recipe -> {
                    Comment comment = new Comment(recipe, author, text.strip());
                    return new CommentDto(commentRepository.save(comment));
                });
    }


    @Override
    @Transactional
    public Optional<CommentDto> updateComment(Long recipeId, Long commentId, User currentUser, String text) {

        return findOwnedComment(recipeId, commentId, currentUser)
                .map(comment -> {
                    comment.setText(text.strip());
                    return new CommentDto(comment);
                });
    }

    @Override
    @Transactional
    public boolean deleteComment(Long recipeId, Long commentId, User currentUser) {
        Optional<Comment> comment = findOwnedComment(recipeId, commentId, currentUser);

        if (comment.isEmpty()) {
            return false;
        }

        commentRepository.delete(comment.get());
        return true;
    }

    private Optional<Comment> findOwnedComment(Long recipeId, Long commentId, User currentUser) {
        return commentRepository
                .findByIdAndRecipe_IdAndRecipe_RemovedAtIsNull(commentId, recipeId)
                .map(comment -> {
                    if (!comment.getAuthor().getId().equals(currentUser.getId())) {
                        throw new AccessDeniedException("You can only modify your own comments.");
                    }
                    return comment;
                });
    }

    @Override
    @Transactional
    public Optional<CommentDto> createReply(Long recipeId, Long parentCommentId, User author, String text) {
        return commentRepository
                .findByIdAndRecipe_IdAndRecipe_RemovedAtIsNull(parentCommentId, recipeId)
                .map(parent -> {
                    Comment reply = new Comment(parent, author, text.strip());
                    return new CommentDto(commentRepository.save(reply));
                });
    }
}