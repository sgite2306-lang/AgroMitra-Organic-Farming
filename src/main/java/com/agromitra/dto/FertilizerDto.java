package com.agromitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record FertilizerDto(
        Long id,

        @NotBlank(message = "Fertilizer name is required")
        @Size(max = 150, message = "Name must be 150 characters or fewer")
        String name,

        @NotBlank(message = "Category is required")
        @Size(max = 60, message = "Category must be 60 characters or fewer")
        String category,

        @NotBlank(message = "Description is required")
        String description,

        @NotBlank(message = "Ingredients are required")
        String ingredients,

        @NotBlank(message = "Preparation method is required")
        String preparationMethod,

        @NotBlank(message = "Application rate is required")
        @Size(max = 255, message = "Application rate must be 255 characters or fewer")
        String applicationRate,

        @NotBlank(message = "Benefits are required")
        String benefits,

        @NotBlank(message = "Best-for crops are required")
        @Size(max = 255, message = "Best-for crops must be 255 characters or fewer")
        String bestForCrops,

        @Size(max = 500, message = "Image URL must be 500 characters or fewer")
        String imageUrl,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
