package com.cajkaisinovi.recipes.domain;

import com.cajkaisinovi.recipes.domain.user.User;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "pantry_items")
public class PantryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    private String brand;

    private Double quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id")
    private MeasurementUnit unit;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    protected PantryItem() {
    }

    public PantryItem(
            User owner,
            Ingredient ingredient,
            String brand,
            Double quantity,
            MeasurementUnit unit,
            LocalDate expirationDate) {
        this.owner = owner;
        update(ingredient, brand, quantity, unit, expirationDate);
    }

    public Long getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public String getBrand() {
        return brand;
    }

    public Double getQuantity() {
        return quantity;
    }

    public MeasurementUnit getUnit() {
        return unit;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void update(
            Ingredient ingredient,
            String brand,
            Double quantity,
            MeasurementUnit unit,
            LocalDate expirationDate) {
        this.ingredient = ingredient;
        this.brand = brand;
        this.quantity = quantity;
        this.unit = unit;
        this.expirationDate = expirationDate;
    }
}