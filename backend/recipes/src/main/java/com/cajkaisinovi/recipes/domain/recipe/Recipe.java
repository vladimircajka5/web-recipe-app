package com.cajkaisinovi.recipes.domain;

import com.cajkaisinovi.recipes.domain.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.jdbc.Expectation;

@Entity
@Table(name = "recipes")
@SQLDelete(sql = """
        UPDATE recipes
        SET removed_at = LOCALTIMESTAMP
        WHERE id = ? AND removed_at IS NULL
        """, verify = Expectation.None.class)
@SQLRestriction("removed_at IS NULL")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 2000)
    private String description;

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

    @Column(nullable = false)
    private int servings;

    @Column(nullable = false)
    private int preparationTime;

    private String mainPhotoUrl;

    @ElementCollection
    @CollectionTable(name = "recipe_additional_photos",
            joinColumns = @JoinColumn(name = "recipe_id"))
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

    @Column(name = "removed_at")
    private LocalDateTime removedAt;

    @Column(name = "main_photo_removed_at")
    private LocalDateTime mainPhotoRemovedAt;

    @Column(length = 255)
    private String authorRegion;


    public Recipe() {
    }

    public Recipe(String name, String description, User author,
                  MealType mealType, DishType dishType,
                  DietaryType dietaryType, int servings,
                  int preparationTime, String mainPhotoUrl,
                  LocalDateTime creationDate, String origin,
                  String originStory) {

        this.name = name;
        this.description = description;
        this.author = author;
        this.authorRegion = author.getRegion();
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public MealType getMealType() {
        return mealType;
    }

    public void setMealType(MealType mealType) {
        this.mealType = mealType;
    }

    public DishType getDishType() {
        return dishType;
    }

    public void setDishType(DishType dishType) {
        this.dishType = dishType;
    }

    public DietaryType getDietaryType() {
        return dietaryType;
    }

    public void setDietaryType(DietaryType dietaryType) {
        this.dietaryType = dietaryType;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public int getPreparationTime() {
        return preparationTime;
    }

    public void setPreparationTime(int preparationTime) {
        this.preparationTime = preparationTime;
    }

    public String getMainPhotoUrl() {
        return mainPhotoUrl;
    }

    public void setMainPhotoUrl(String mainPhotoUrl) {
        this.mainPhotoUrl = mainPhotoUrl;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public String getOriginStory() {
        return originStory;
    }

    public void setOriginStory(String originStory) {
        this.originStory = originStory;
    }

    public String getOrigin() { return origin; }

    public void setOrigin(String origin) { this.origin = origin; }

    public boolean isPubliclyVisible() {
        return removedAt == null;
    }

    public String getAuthorRegion() { return authorRegion;  }

    public void setAuthorRegion(String authorRegion) {  this.authorRegion = authorRegion;   }

    public List<String> getAdditionalPhotoUrls() {
        return additionalPhotoUrls;
    }

    public void setAdditionalPhotoUrls(List<String> additionalPhotoUrls) {
        this.additionalPhotoUrls = additionalPhotoUrls;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getUploadedVideoUrl() {
        return uploadedVideoUrl;
    }

    public void setUploadedVideoUrl(String uploadedVideoUrl) {
        this.uploadedVideoUrl = uploadedVideoUrl;
    }
}
