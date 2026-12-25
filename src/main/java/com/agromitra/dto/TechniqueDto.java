package com.agromitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record TechniqueDto(
        Long id,

        @NotBlank(message = "Technique title is required")
        @Size(max = 160, message = "Title must be 160 characters or fewer")
        String title,

        @NotBlank(message = "Category is required")
        @Size(max = 60, message = "Category must be 60 characters or fewer")
        String category,

        @NotBlank(message = "Summary is required")
        String summary,

        @NotBlank(message = "Detailed steps are required")
        String detailedSteps,

        @NotBlank(message = "Benefits are required")
        String benefits,

        @NotBlank(message = "Resource requirements are required")
        @Size(max = 300, message = "Resource requirements must be 300 characters or fewer")
        String resourceRequirements,

        @NotBlank(message = "Season applicability is required")
        @Size(max = 120, message = "Season applicability must be 120 characters or fewer")
        String seasonApplicability,

        @Size(max = 500, message = "Image URL must be 500 characters or fewer")
        String imageUrl,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
