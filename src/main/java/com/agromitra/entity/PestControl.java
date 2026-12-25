package com.agromitra.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pest_controls",
        uniqueConstraints = @UniqueConstraint(name = "uk_pest_controls_name", columnNames = "name"),
        indexes = {
                @Index(name = "idx_pest_controls_category", columnList = "category"),
                @Index(name = "idx_pest_controls_target", columnList = "pest_target")
        })
public class PestControl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "pest_target", nullable = false, length = 200)
    private String pestTarget;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String ingredients;

    @Column(name = "preparation_method", nullable = false, columnDefinition = "TEXT")
    private String preparationMethod;

    @Column(name = "application_method", nullable = false, columnDefinition = "TEXT")
    private String applicationMethod;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String precautions;

    @Column(name = "effectiveness_notes", nullable = false, length = 300)
    private String effectivenessNotes;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public PestControl() {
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

    public String getPestTarget() {
        return pestTarget;
    }

    public void setPestTarget(String pestTarget) {
        this.pestTarget = pestTarget;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getPreparationMethod() {
        return preparationMethod;
    }

    public void setPreparationMethod(String preparationMethod) {
        this.preparationMethod = preparationMethod;
    }

    public String getApplicationMethod() {
        return applicationMethod;
    }

    public void setApplicationMethod(String applicationMethod) {
        this.applicationMethod = applicationMethod;
    }

    public String getPrecautions() {
        return precautions;
    }

    public void setPrecautions(String precautions) {
        this.precautions = precautions;
    }

    public String getEffectivenessNotes() {
        return effectivenessNotes;
    }

    public void setEffectivenessNotes(String effectivenessNotes) {
        this.effectivenessNotes = effectivenessNotes;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
