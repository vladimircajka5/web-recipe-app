package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.UpdateCommentDto;
import com.cajkaisinovi.recipes.dto.comment.CommentDto;
import com.cajkaisinovi.recipes.dto.comment.CreateCommentDto;
import com.cajkaisinovi.recipes.service.ICommentService;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/recipes/{recipeId}/comments")
public class CommentController {
	
	@Autowired
    private ICommentService commentService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CommentDto>> getComments(
            @PathVariable("recipeId") long recipeId,
            @RequestParam(name = "direction", defaultValue = "DESC") Sort.Direction direction) {
        return commentService.findRecipeComments(recipeId, direction)
                .map(comments -> new ResponseEntity<List<CommentDto>>(comments, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<List<CommentDto>>(HttpStatus.NOT_FOUND));
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CommentDto> createComment(
            @PathVariable("recipeId") long recipeId,
            @Valid @RequestBody CreateCommentDto dto,
            @AuthenticationPrincipal User author) {
        return createdComment(commentService.createComment(recipeId, author, dto.text(), List.of()));
    }

    @PostMapping(
            value = "/{commentId}/replies",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CommentDto> createReply(
            @PathVariable("recipeId") Long recipeId,
            @PathVariable("commentId") Long commentId,
            @Valid @RequestBody CreateCommentDto dto,
            @AuthenticationPrincipal User author) {
        return createdComment(commentService.createReply(recipeId, commentId, author, dto.text(), List.of()));
    }

    @PutMapping(
            value = "/{commentId}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CommentDto> updateComment(
            @PathVariable("recipeId") Long recipeId,
            @PathVariable("commentId") Long commentId,
            @Valid @RequestBody UpdateCommentDto dto,
            @AuthenticationPrincipal User currentUser) {
        return commentService.updateComment(recipeId, commentId, currentUser, dto.text(), dto.removedPhotoIds())
                .map(comment -> new ResponseEntity<>(comment, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable("recipeId") Long recipeId,
            @PathVariable("commentId") Long commentId,
            @AuthenticationPrincipal User currentUser) {

        boolean deleted = commentService.deleteComment(recipeId, commentId, currentUser);
        return new ResponseEntity<>(deleted ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND);
    }

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CommentDto> createCommentWithPhotos(
            @PathVariable("recipeId") Long recipeId,
            @Valid @RequestPart("comment") CreateCommentDto dto,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos,
            @AuthenticationPrincipal User author) {
        return createdComment(commentService.createComment(recipeId, author, dto.text(), photos));
    }

    @PostMapping(
            value = "/{commentId}/replies",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CommentDto> createReplyWithPhotos(
            @PathVariable("recipeId") Long recipeId,
            @PathVariable("commentId") Long commentId,
            @Valid @RequestPart("comment") CreateCommentDto dto,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos,
            @AuthenticationPrincipal User author) {
        return createdComment(commentService.createReply(recipeId, commentId, author, dto.text(), photos));
    }

    private ResponseEntity<CommentDto> createdComment(Optional<CommentDto> result) {
        return result.map(comment -> new ResponseEntity<>(comment, HttpStatus.CREATED))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleInvalidComment(IllegalArgumentException exception) {
        return new ResponseEntity<>(Map.of("message", exception.getMessage()), HttpStatus.BAD_REQUEST);
    }
}