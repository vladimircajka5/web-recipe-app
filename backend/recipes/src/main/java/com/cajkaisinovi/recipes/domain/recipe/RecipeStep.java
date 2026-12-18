package com.cajkaisinovi.recipes.domain.recipe;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Represents an ordered preparation step with instructions, duration and photos
@Entity
@Table(name = "recipe_steps")
public class RecipeStep {

    // ===== Attributes =====

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PreparationType preparationType;

    private Integer duration;

    @Column(name = "step_position", nullable = false)
    private int position;

    @ElementCollection
    @CollectionTable(name = "recipe_step_photos", joinColumns = @JoinColumn(name = "step_id"))
    @OrderColumn(name = "photo_position")
    @Column(name = "photo_url", nullable = false, length = 2048)
    private List<String> photoUrls = new ArrayList<>();


    // ===== Relationships =====

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;


    // ===== Constructors =====

    protected RecipeStep() {
    }

    public RecipeStep(
            Recipe recipe,
            String title,
            String description,
            PreparationType preparationType,
            Integer duration,
            int position) {

        this.recipe = recipe;
        this.title = title;
        this.description = description;
        this.preparationType = preparationType;
        this.duration = duration;
        this.position = position;
    }


    // ===== Getters =====

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public PreparationType getPreparationType() {
        return preparationType;
    }

    public Integer getDuration() {
        return duration;
    }

    public int getPosition() {
        return position;
    }

    public List<String> getPhotoUrls() {
        return photoUrls;
    }

    public Recipe getRecipe() {
        return recipe;
    }
}