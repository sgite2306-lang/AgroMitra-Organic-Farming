package com.agromitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record PestControlDto(
        Long id,

        @NotBlank(message = "Pest control name is required")
        @Size(max = 150, message = "Name must be 150 characters or fewer")
        String name,

        @NotBlank(message = "Target pests are required")
        @Size(max = 200, message = "Target pests must be 200 characters or fewer")
        String pestTarget,

        @NotBlank(message = "Category is required")
        @Size(max = 60, message = "Category must be 60 characters or fewer")
        String category,

        @NotBlank(message = "Description is required")
        String description,

        @NotBlank(message = "Ingredients are required")
        String ingredients,

        @NotBlank(message = "Preparation method is required")
        String preparationMethod,

        @NotBlank(message = "Application method is required")
        String applicationMethod,

        @NotBlank(message = "Precautions are required")
        String precautions,

        @NotBlank(message = "Effectiveness notes are required")
        @Size(max = 300, message = "Effectiveness notes must be 300 characters or fewer")
        String effectivenessNotes,

        @Size(max = 500, message = "Image URL must be 500 characters or fewer")
        String imageUrl,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
