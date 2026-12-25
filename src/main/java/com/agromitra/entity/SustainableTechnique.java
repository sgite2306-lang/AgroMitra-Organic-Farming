package com.agromitra.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sustainable_techniques",
        uniqueConstraints = @UniqueConstraint(name = "uk_sustainable_techniques_title", columnNames = "title"),
        indexes = @Index(name = "idx_techniques_category", columnList = "category"))
public class SustainableTechnique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(name = "detailed_steps", nullable = false, columnDefinition = "TEXT")
    private String detailedSteps;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String benefits;

    @Column(name = "resource_requirements", nullable = false, length = 300)
    private String resourceRequirements;

    @Column(name = "season_applicability", nullable = false, length = 120)
    private String seasonApplicability;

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

    public SustainableTechnique() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getDetailedSteps() {
        return detailedSteps;
    }

    public void setDetailedSteps(String detailedSteps) {
        this.detailedSteps = detailedSteps;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public String getResourceRequirements() {
        return resourceRequirements;
    }

    public void setResourceRequirements(String resourceRequirements) {
        this.resourceRequirements = resourceRequirements;
    }

    public String getSeasonApplicability() {
        return seasonApplicability;
    }

    public void setSeasonApplicability(String seasonApplicability) {
        this.seasonApplicability = seasonApplicability;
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
