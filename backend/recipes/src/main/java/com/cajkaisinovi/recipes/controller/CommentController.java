package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.CommentDto;
import com.cajkaisinovi.recipes.dto.CreateCommentDto;
import com.cajkaisinovi.recipes.service.ICommentService;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

        return commentService.createComment(recipeId, author, dto.text())
                .map(comment -> new ResponseEntity<CommentDto>(comment, HttpStatus.CREATED))
                .orElseGet(() -> new ResponseEntity<CommentDto>(HttpStatus.NOT_FOUND));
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
        return commentService.createReply(recipeId, commentId, author, dto.text())
                .map(reply -> new ResponseEntity<>(reply, HttpStatus.CREATED))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping(
            value = "/{commentId}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CommentDto> updateComment(
            @PathVariable("recipeId") Long recipeId,
            @PathVariable("commentId") Long commentId,
            @Valid @RequestBody CreateCommentDto dto,
            @AuthenticationPrincipal User currentUser) {

        return commentService.updateComment(recipeId, commentId, currentUser, dto.text())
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
}