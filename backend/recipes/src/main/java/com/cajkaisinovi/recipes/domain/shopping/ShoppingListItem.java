package com.cajkaisinovi.recipes.domain.shopping;

import com.cajkaisinovi.recipes.domain.Ingredient;
import com.cajkaisinovi.recipes.domain.MeasurementUnit;
import jakarta.persistence.*;

@Entity
@Table(name = "shopping_list_items")
public class ShoppingListItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shopping_list_id", nullable = false, updatable = false)
    private ShoppingList shoppingList;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id", nullable = false, updatable = false)
    private Ingredient ingredient;

    @Column(nullable = false)
    private boolean purchased;

    @Column(name = "purchased_by_auto_archive", nullable = false)
    private boolean purchasedByAutoArchive;

    private Double quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id")
    private MeasurementUnit unit;

    protected ShoppingListItem() {
    }

    public ShoppingListItem(
            ShoppingList shoppingList, Ingredient ingredient, Double quantity, MeasurementUnit unit) {
        this.shoppingList = shoppingList;
        this.ingredient = ingredient;
        updateAmount(quantity, unit);
    }

    public void updateAmount(Double quantity, MeasurementUnit unit) {
        this.quantity = quantity;
        this.unit = unit;
    }

    public Long getId() {
        return id;
    }

    public ShoppingList getShoppingList() {
        return shoppingList;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public boolean isPurchased() {
        return purchased;
    }

    public void setPurchased(boolean purchased) {
        this.purchased = purchased;
    }

    public boolean isPurchasedByAutoArchive() {
        return purchasedByAutoArchive;
    }

    public void markPurchasedByAutoArchive() {
        this.purchasedByAutoArchive = true;
    }

    public void undoAutoArchivePurchase() {
        this.purchased = false;
        this.purchasedByAutoArchive = false;
    }

    public Double getQuantity() {
        return quantity;
    }

    public MeasurementUnit getUnit() {
        return unit;
    }
}
