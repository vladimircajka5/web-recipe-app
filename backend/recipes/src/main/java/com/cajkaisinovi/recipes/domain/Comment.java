package com.cajkaisinovi.recipes.domain;

import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.domain.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @NotBlank
    @Column(nullable = false, columnDefinition = "text")
    private String text;

    @ElementCollection
    @CollectionTable(
            name = "comment_photos",
            joinColumns = @JoinColumn(name = "comment_id")
    )
    @OrderColumn(name = "photo_position")
    @Column(name = "media_id", nullable = false, length = 36)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<String> photoIds = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id", foreignKey = @ForeignKey(name = "fk_comments_parent_comment"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Comment parent;

    protected Comment() {
    }

    public Comment(Recipe recipe, User author, String text) {
        this.recipe = recipe;
        this.author = author;
        this.text = text;
    }

    public Comment(Comment parent, User author, String text) {
        this(parent.getRecipe(), author, text);
        this.parent = parent;
    }

    @PrePersist
    private void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    private void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public User getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Comment getParent() {
        return parent;
    }

    public List<String> getPhotoIds() {
        return photoIds;
    }
}