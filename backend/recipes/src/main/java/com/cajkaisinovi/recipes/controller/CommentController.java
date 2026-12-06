package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.CommentDto;
import com.cajkaisinovi.recipes.dto.CreateCommentDto;
import com.cajkaisinovi.recipes.service.ICommentService;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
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
            @PathVariable("recipeId") long recipeId) {

        return commentService.findRecipeComments(recipeId)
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
}