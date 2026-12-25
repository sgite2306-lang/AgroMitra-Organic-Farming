package com.agromitra.dto;

import java.util.List;

public record DashboardStatsDto(
        long fertilizerCount,
        long pestControlCount,
        long techniqueCount,
        long cropCount,
        long totalGuides,
        List<FertilizerDto> featuredFertilizers,
        List<PestControlDto> featuredPestControls,
        List<TechniqueDto> featuredTechniques,
        List<CropGuidanceDto> featuredCrops
) {
}
