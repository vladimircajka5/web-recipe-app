package com.cajkaisinovi.recipes.domain.shopping;

import com.cajkaisinovi.recipes.domain.user.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "shopping_lists")
public class ShoppingList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    private User owner;

    @Column(nullable = false)
    private String name;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "planned_shopping_at")
    private Instant plannedShoppingAt;

    @Column(name = "planned_shopping_zone", length = 64)
    private String plannedShoppingZone;

    protected ShoppingList() {
    }

    public ShoppingList(
            User owner, String name, Instant plannedShoppingAt, String plannedShoppingZone) {
        this.owner = owner;
        this.createdAt = Instant.now();
        updateDetails(name, plannedShoppingAt, plannedShoppingZone);
    }

    public void updateDetails(String name, Instant plannedShoppingAt, String plannedShoppingZone) {
        this.name = name;
        this.plannedShoppingAt = plannedShoppingAt;
        this.plannedShoppingZone = plannedShoppingZone;
    }

    public Long getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public String getName() {
        return name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPlannedShoppingAt() {
        return plannedShoppingAt;
    }

    public String getPlannedShoppingZone() {
        return plannedShoppingZone;
    }
}