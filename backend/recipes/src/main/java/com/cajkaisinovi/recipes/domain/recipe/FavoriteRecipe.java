package com.cajkaisinovi.recipes.domain.recipe;

import com.cajkaisinovi.recipes.domain.user.User;
import jakarta.persistence.*;

// Represents a private favorite recipe saved by a user
@Entity
@Table(name = "favorite_recipes", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "recipe_id"}))
public class FavoriteRecipe {

    // ===== Attributes =====

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // ===== Relationships =====

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;


    // ===== Constructors =====

    protected FavoriteRecipe() {
    }

    public FavoriteRecipe(User user, Recipe recipe) {
        this.user = user;
        this.recipe = recipe;
    }
}