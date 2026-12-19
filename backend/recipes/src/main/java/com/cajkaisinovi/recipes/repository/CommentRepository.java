package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Comment;
import com.cajkaisinovi.recipes.dto.report.ReportedCommentDetails;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

	Optional<Comment> findByIdAndRecipe_IdAndRecipe_RemovedAtIsNull(
			Long commentId, Long recipeId);

	boolean existsByIdAndRecipe_RemovedAtIsNull(Long id);

	@Query("""
    SELECT c
    FROM Comment c
    JOIN FETCH c.author
    LEFT JOIN FETCH c.photoIds
    WHERE c.recipe.id = :recipeId
    """)
	List<Comment> findByRecipeId(@Param("recipeId") Long recipeId, Sort sort);

	@Query(value = """
        SELECT c.id,
               r.id AS "recipeId",
               r.name AS "recipeName",
               u.username AS "authorUsername",
               c.text,
               (r.removed_at IS NULL) AS "recipeVisible"
        FROM comments c
        JOIN recipes r ON r.id = c.recipe_id
        JOIN app_users u ON u.id = c.author_id
        WHERE c.id IN (:ids)
        """, nativeQuery = true)
	List<ReportedCommentDetails> findReportDetailsByIds(@Param("ids") List<Long> ids);

	@Modifying
	@Query("""
        DELETE FROM Comment reportedComment
        WHERE reportedComment.id = :id
        """)
	void deleteReportedComment(@Param("id") Long id);

	@Query("""
    SELECT 
    CASE 
   		WHEN COUNT(c) > 0 THEN true ELSE false 
    END
    FROM Comment c
    JOIN c.photoIds photoId
    WHERE c.recipe.id = :recipeId
      AND photoId = :mediaId
    """)
	boolean existsPhotoOnRecipe(
			@Param("recipeId") Long recipeId,
			@Param("mediaId") String mediaId);
}