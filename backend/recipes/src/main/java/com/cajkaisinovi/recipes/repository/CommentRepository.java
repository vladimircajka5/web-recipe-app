package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Comment;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
	@EntityGraph(attributePaths = "author")
    List<Comment> findByRecipe_IdOrderByCreatedAtDescIdDesc(Long recipeId);
	
	@EntityGraph(attributePaths = {"recipe", "author"})
	List<Comment> findAllByIdIn(List<Long> ids);
}