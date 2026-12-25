package com.agromitra.dto;

import java.util.List;

public record SearchResultDto(
        String query,
        String type,
        int totalCount,
        List<FertilizerDto> fertilizers,
        List<PestControlDto> pestControls,
        List<TechniqueDto> techniques,
        List<CropGuidanceDto> crops
) {
}
