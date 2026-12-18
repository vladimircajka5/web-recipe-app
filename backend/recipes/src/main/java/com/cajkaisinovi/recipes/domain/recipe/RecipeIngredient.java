package com.cajkaisinovi.recipes.domain.recipe;

import com.cajkaisinovi.recipes.domain.Ingredient;
import com.cajkaisinovi.recipes.domain.MeasurementUnit;
import jakarta.persistence.*;

// Represents an ingredient in a recipe with its quantity, measurement unit and position
@Entity
@Table(name = "recipe_ingredients")
public class RecipeIngredient {

    // ===== Attributes =====

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double quantity;

    @Column(name = "ingredient_position", nullable = false)
    private int position;


    // ===== Relationships =====

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id")
    private MeasurementUnit unit;


    // ===== Constructors =====

    protected RecipeIngredient() {
    }

    public RecipeIngredient(Recipe recipe, Ingredient ingredient, Double quantity, MeasurementUnit unit, int position) {
        this.recipe = recipe;
        this.ingredient = ingredient;
        this.quantity = quantity;
        this.unit = unit;
        this.position = position;
    }


    // ===== Getters =====

    public Long getId() {
        return id;
    }

    public Double getQuantity() {
        return quantity;
    }

    public int getPosition() {
        return position;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public MeasurementUnit getUnit() {
        return unit;
    }
}