package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.comment.CommentDto;
import org.springframework.data.domain.Sort;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface ICommentService {

    boolean deleteComment(Long recipeId, Long commentId, User currentUser);

    Optional<CommentDto> updateComment(
            Long recipeId, Long commentId, User currentUser, String text, List<String> removedPhotoIds);

    Optional<List<CommentDto>> findRecipeComments(Long recipeId, Sort.Direction direction);

    Optional<CommentDto> createComment(
            Long recipeId, User author, String text, List<MultipartFile> photos);

    Optional<CommentDto> createReply(
            Long recipeId, Long parentCommentId, User author, String text, List<MultipartFile> photos);
}