package com.cajkaisinovi.recipes.domain;

import java.util.HashSet;
import java.util.Set;

import com.cajkaisinovi.recipes.domain.classification.Allergen;
import com.cajkaisinovi.recipes.domain.classification.IngredientCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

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

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
    		name = "ingredient_allergens", 
    		joinColumns = @JoinColumn(name = "ingredient_id"),
    		inverseJoinColumns = @JoinColumn(name = "allergen_id")
    )
    private Set<Allergen> allergens = new HashSet<>();
   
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
    
    public Set<Allergen> getAllergens() {
        return allergens;
    }

    public void setAllergens(Set<Allergen> allergens) {
        this.allergens.clear();
        this.allergens.addAll(allergens);
    }
}