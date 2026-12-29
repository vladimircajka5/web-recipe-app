package com.cajkaisinovi.recipes.domain.recipe;

import com.cajkaisinovi.recipes.domain.classification.DietaryType;
import com.cajkaisinovi.recipes.domain.classification.DishType;
import com.cajkaisinovi.recipes.domain.classification.MealType;
import com.cajkaisinovi.recipes.domain.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.jdbc.Expectation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Represents a published recipe with its basic information, media and classifications
@Entity
@Table(name = "recipes")
@SQLDelete(sql = """
        UPDATE recipes
        SET removed_at = LOCALTIMESTAMP
        WHERE id = ? AND removed_at IS NULL
        """, verify = Expectation.None.class)
@SQLRestriction("removed_at IS NULL")
public class Recipe {

    // ===== Attributes =====

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private int servings;

    @Column(nullable = false)
    private int preparationTime;

    private String mainPhotoUrl;

    @ElementCollection
    @CollectionTable(name = "recipe_additional_photos", joinColumns = @JoinColumn(name = "recipe_id"))
    @OrderColumn(name = "position")
    @Column(name = "photo_url", nullable = false, length = 2048)
    private List<String> additionalPhotoUrls = new ArrayList<>();

    @Column(length = 2048)
    private String videoUrl;

    @Column(length = 2048)
    private String uploadedVideoUrl;

    @Column(nullable = false)
    private LocalDateTime creationDate;

    @Column(length = 255)
    private String origin;

    @Column(length = 2000)
    private String originStory;

    @Column(length = 255)
    private String originCountry;

    @Column(length = 255)
    private String originRegion;

    @Column(length = 255)
    private String originCity;

    @Column(precision = 9, scale = 6)
    private BigDecimal originLatitude;

    @Column(precision = 9, scale = 6)
    private BigDecimal originLongitude;

    @Column(name = "removed_at")
    private LocalDateTime removedAt;

    @Column(name = "main_photo_removed_at")
    private LocalDateTime mainPhotoRemovedAt;

    @Column(length = 255)
    private String authorRegion;

    @Column(precision = 9, scale = 6)
    private BigDecimal authorRegionLatitude;

    @Column(precision = 9, scale = 6)
    private BigDecimal authorRegionLongitude;

    @Column(length = 2000)
    private String modificationDescription;

    @Column(name = "original_recipe_id", insertable = false, updatable = false)
    private Long originalRecipeId;

    // ===== Relationships =====

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne
    @JoinColumn(name = "meal_type_id", nullable = false)
    private MealType mealType;

    @ManyToOne
    @JoinColumn(name = "dish_type_id", nullable = false)
    private DishType dishType;

    @ManyToOne
    @JoinColumn(name = "dietary_type_id", nullable = false)
    private DietaryType dietaryType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_recipe_id", updatable = false)
    private Recipe originalRecipe;


    // ===== Constructors =====

    public Recipe() {
    }

    public Recipe(
            String name,
            String description,
            User author,
            MealType mealType,
            DishType dishType,
            DietaryType dietaryType,
            int servings,
            int preparationTime,
            String mainPhotoUrl,
            LocalDateTime creationDate,
            String origin,
            String originStory) {

        this.name = name;
        this.description = description;
        this.author = author;

        // Preserves the author's region at the time of recipe creation
        this.authorRegion = author.getRegion();
        this.authorRegionLatitude = author.getRegionLatitude();
        this.authorRegionLongitude = author.getRegionLongitude();

        this.mealType = mealType;
        this.dishType = dishType;
        this.dietaryType = dietaryType;
        this.servings = servings;
        this.preparationTime = preparationTime;
        this.mainPhotoUrl = mainPhotoUrl;
        this.creationDate = creationDate;
        this.origin = origin;
        this.originStory = originStory;
    }


    // ===== Recipe visibility =====

    public boolean isPubliclyVisible() {
        return removedAt == null;
    }


    // ===== Getters =====

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getServings() {
        return servings;
    }

    public int getPreparationTime() {
        return preparationTime;
    }

    public String getMainPhotoUrl() {
        return mainPhotoUrl;
    }

    public List<String> getAdditionalPhotoUrls() {
        return additionalPhotoUrls;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public String getUploadedVideoUrl() {
        return uploadedVideoUrl;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public String getOrigin() {
        return origin;
    }

    public String getOriginStory() {
        return originStory;
    }

    public String getAuthorRegion() {
        return authorRegion;
    }

    public User getAuthor() {
        return author;
    }

    public MealType getMealType() {
        return mealType;
    }

    public DishType getDishType() {
        return dishType;
    }

    public DietaryType getDietaryType() {
        return dietaryType;
    }

    public BigDecimal getAuthorRegionLongitude() { return authorRegionLongitude; }

    public BigDecimal getAuthorRegionLatitude() { return authorRegionLatitude; }

    public BigDecimal getOriginLongitude() { return originLongitude; }

    public BigDecimal getOriginLatitude() { return originLatitude; }

    public String getOriginCity() { return originCity; }

    public String getOriginRegion() { return originRegion; }

    public String getOriginCountry() { return originCountry; }

    public String getModificationDescription() { return modificationDescription; }

    public Recipe getOriginalRecipe() { return originalRecipe; }

    public Long getOriginalRecipeId() { return originalRecipeId; }

    // ===== Setters =====

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public void setPreparationTime(int preparationTime) {
        this.preparationTime = preparationTime;
    }

    public void setMainPhotoUrl(String mainPhotoUrl) {
        this.mainPhotoUrl = mainPhotoUrl;
    }

    public void setAdditionalPhotoUrls(List<String> additionalPhotoUrls) {
        this.additionalPhotoUrls = additionalPhotoUrls;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public void setUploadedVideoUrl(String uploadedVideoUrl) {
        this.uploadedVideoUrl = uploadedVideoUrl;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public void setOriginStory(String originStory) {
        this.originStory = originStory;
    }

    public void setAuthorRegion(String authorRegion) {
        this.authorRegion = authorRegion;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public void setMealType(MealType mealType) {
        this.mealType = mealType;
    }

    public void setDishType(DishType dishType) {
        this.dishType = dishType;
    }

    public void setDietaryType(DietaryType dietaryType) {
        this.dietaryType = dietaryType;
    }

    public void setOriginCountry(String originCountry) { this.originCountry = originCountry; }

    public void setOriginRegion(String originRegion) { this.originRegion = originRegion; }

    public void setOriginCity(String originCity) { this.originCity = originCity; }

    public void setOriginLatitude(BigDecimal originLatitude) { this.originLatitude = originLatitude; }

    public void setOriginLongitude(BigDecimal originLongitude) { this.originLongitude = originLongitude; }

    public void setAuthorRegionLatitude(BigDecimal authorRegionLatitude) { this.authorRegionLatitude = authorRegionLatitude; }

    public void setAuthorRegionLongitude(BigDecimal authorRegionLongitude) { this.authorRegionLongitude = authorRegionLongitude; }

    public void setModificationDescription(String modificationDescription) { this.modificationDescription = modificationDescription;}

    public void setOriginalRecipe(Recipe originalRecipe) {
        this.originalRecipe = originalRecipe;
        this.originalRecipeId = originalRecipe == null ? null : originalRecipe.getId();
    }
}