package com.agromitra.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record CropGuidanceDto(
        Long id,

        @NotBlank(message = "Crop name is required")
        @Size(max = 120, message = "Crop name must be 120 characters or fewer")
        String cropName,

        @NotBlank(message = "Crop type is required")
        @Size(max = 60, message = "Crop type must be 60 characters or fewer")
        String cropType,

        @NotBlank(message = "Season is required")
        @Size(max = 40, message = "Season must be 40 characters or fewer")
        String season,

        @NotBlank(message = "Soil type is required")
        @Size(max = 180, message = "Soil type must be 180 characters or fewer")
        String soilType,

        @NotBlank(message = "Water requirement is required")
        @Size(max = 180, message = "Water requirement must be 180 characters or fewer")
        String waterRequirement,

        @NotBlank(message = "Spacing is required")
        @Size(max = 120, message = "Spacing must be 120 characters or fewer")
        String spacing,

        @NotNull(message = "Duration in days is required")
        @Min(value = 15, message = "Duration must be at least 15 days")
        @Max(value = 730, message = "Duration must be 730 days or fewer")
        Integer durationDays,

        @NotBlank(message = "Organic nutrient plan is required")
        String organicNutrientPlan,

        @NotBlank(message = "Pest management tips are required")
        String pestManagementTips,

        @NotBlank(message = "Harvest notes are required")
        String harvestNotes,

        Long recommendedFertilizerId,
        String recommendedFertilizerName,

        Long recommendedPestControlId,
        String recommendedPestControlName,

        @Size(max = 500, message = "Image URL must be 500 characters or fewer")
        String imageUrl,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
