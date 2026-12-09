package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Comment;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

	boolean existsByIdAndRecipe_RemovedAtIsNull(Long id);

	@EntityGraph(attributePaths = "author")
    List<Comment> findByRecipe_IdOrderByCreatedAtDescIdDesc(Long recipeId);
	
	@EntityGraph(attributePaths = {"recipe", "author"})
	List<Comment> findAllByIdIn(List<Long> ids);

	@Override
	@EntityGraph(attributePaths = {"recipe", "author"})
    Optional<Comment> findById(Long id);

	@Modifying
	@Query("""
        DELETE FROM Comment reportedComment
        WHERE reportedComment.id = :id
        """)
	int deleteReportedComment(@Param("id") Long id);
}