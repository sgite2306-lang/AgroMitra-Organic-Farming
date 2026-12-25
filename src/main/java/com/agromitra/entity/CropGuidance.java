package com.agromitra.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDateTime;

@Entity
@Table(name = "crop_guidance",
        uniqueConstraints = @UniqueConstraint(name = "uk_crop_guidance_name", columnNames = "crop_name"),
        indexes = {
                @Index(name = "idx_crop_type", columnList = "crop_type"),
                @Index(name = "idx_crop_season", columnList = "season")
        })
public class CropGuidance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "crop_name", nullable = false, length = 120)
    private String cropName;

    @Column(name = "crop_type", nullable = false, length = 60)
    private String cropType;

    @Column(nullable = false, length = 40)
    private String season;

    @Column(name = "soil_type", nullable = false, length = 180)
    private String soilType;

    @Column(name = "water_requirement", nullable = false, length = 180)
    private String waterRequirement;

    @Column(nullable = false, length = 120)
    private String spacing;

    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    @Column(name = "organic_nutrient_plan", nullable = false, columnDefinition = "TEXT")
    private String organicNutrientPlan;

    @Column(name = "pest_management_tips", nullable = false, columnDefinition = "TEXT")
    private String pestManagementTips;

    @Column(name = "harvest_notes", nullable = false, columnDefinition = "TEXT")
    private String harvestNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recommended_fertilizer_id",
            foreignKey = @ForeignKey(name = "fk_crop_recommended_fertilizer"))
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private OrganicFertilizer recommendedFertilizer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recommended_pest_control_id",
            foreignKey = @ForeignKey(name = "fk_crop_recommended_pest_control"))
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private PestControl recommendedPestControl;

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

    public CropGuidance() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String cropName) {
        this.cropName = cropName;
    }

    public String getCropType() {
        return cropType;
    }

    public void setCropType(String cropType) {
        this.cropType = cropType;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public String getWaterRequirement() {
        return waterRequirement;
    }

    public void setWaterRequirement(String waterRequirement) {
        this.waterRequirement = waterRequirement;
    }

    public String getSpacing() {
        return spacing;
    }

    public void setSpacing(String spacing) {
        this.spacing = spacing;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }

    public String getOrganicNutrientPlan() {
        return organicNutrientPlan;
    }

    public void setOrganicNutrientPlan(String organicNutrientPlan) {
        this.organicNutrientPlan = organicNutrientPlan;
    }

    public String getPestManagementTips() {
        return pestManagementTips;
    }

    public void setPestManagementTips(String pestManagementTips) {
        this.pestManagementTips = pestManagementTips;
    }

    public String getHarvestNotes() {
        return harvestNotes;
    }

    public void setHarvestNotes(String harvestNotes) {
        this.harvestNotes = harvestNotes;
    }

    public OrganicFertilizer getRecommendedFertilizer() {
        return recommendedFertilizer;
    }

    public void setRecommendedFertilizer(OrganicFertilizer recommendedFertilizer) {
        this.recommendedFertilizer = recommendedFertilizer;
    }

    public PestControl getRecommendedPestControl() {
        return recommendedPestControl;
    }

    public void setRecommendedPestControl(PestControl recommendedPestControl) {
        this.recommendedPestControl = recommendedPestControl;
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
