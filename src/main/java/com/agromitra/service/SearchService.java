package com.agromitra.service;

import com.agromitra.dto.CropGuidanceDto;
import com.agromitra.dto.FertilizerDto;
import com.agromitra.dto.PestControlDto;
import com.agromitra.dto.SearchResultDto;
import com.agromitra.dto.TechniqueDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class SearchService {

    private final FertilizerService fertilizerService;
    private final PestControlService pestControlService;
    private final TechniqueService techniqueService;
    private final CropGuidanceService cropGuidanceService;

    public SearchService(FertilizerService fertilizerService,
                         PestControlService pestControlService,
                         TechniqueService techniqueService,
                         CropGuidanceService cropGuidanceService) {
        this.fertilizerService = fertilizerService;
        this.pestControlService = pestControlService;
        this.techniqueService = techniqueService;
        this.cropGuidanceService = cropGuidanceService;
    }

    @Transactional(readOnly = true)
    public SearchResultDto search(String rawQuery, String rawType) {
        String query = rawQuery == null ? "" : rawQuery.trim();
        String type = normalizeType(rawType);

        List<FertilizerDto> fertilizers = List.of();
        List<PestControlDto> pestControls = List.of();
        List<TechniqueDto> techniques = List.of();
        List<CropGuidanceDto> crops = List.of();

        if ("all".equals(type) || "fertilizer".equals(type)) {
            fertilizers = fertilizerService.findAll(query, null);
        }
        if ("all".equals(type) || "pest".equals(type)) {
            pestControls = pestControlService.findAll(query, null);
        }
        if ("all".equals(type) || "technique".equals(type)) {
            techniques = techniqueService.findAll(query, null);
        }
        if ("all".equals(type) || "crop".equals(type)) {
            crops = cropGuidanceService.findAll(query, null, null);
        }

        int total = fertilizers.size() + pestControls.size() + techniques.size() + crops.size();
        return new SearchResultDto(query, type, total, fertilizers, pestControls, techniques, crops);
    }

    private String normalizeType(String rawType) {
        if (rawType == null || rawType.isBlank()) {
            return "all";
        }
        return switch (rawType.trim().toLowerCase(Locale.ROOT)) {
            case "fertilizer", "fertilizers" -> "fertilizer";
            case "pest", "pests", "pest-control" -> "pest";
            case "technique", "techniques" -> "technique";
            case "crop", "crops" -> "crop";
            default -> "all";
        };
    }
}
