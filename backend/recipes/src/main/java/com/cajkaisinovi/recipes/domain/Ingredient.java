package com.cajkaisinovi.recipes.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "ingredients")
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private IngredientCategory category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "default_unit_id", nullable = false)
    private MeasurementUnit defaultUnit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IngredientKind kind;

    protected Ingredient() {
    }

    public Ingredient(String name, IngredientCategory category,
                      MeasurementUnit defaultUnit, IngredientKind kind) {
        this.name = name;
        this.category = category;
        this.defaultUnit = defaultUnit;
        this.kind = kind;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public IngredientCategory getCategory() {
        return category;
    }

    public MeasurementUnit getDefaultUnit() {
        return defaultUnit;
    }

    public IngredientKind getKind() {
        return kind;
    }
}