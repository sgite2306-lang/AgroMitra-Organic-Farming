package com.agromitra.service;

import com.agromitra.dto.CropGuidanceDto;
import com.agromitra.dto.DashboardStatsDto;
import com.agromitra.dto.FertilizerDto;
import com.agromitra.dto.PestControlDto;
import com.agromitra.dto.TechniqueDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DashboardService {

    private final FertilizerService fertilizerService;
    private final PestControlService pestControlService;
    private final TechniqueService techniqueService;
    private final CropGuidanceService cropGuidanceService;

    public DashboardService(FertilizerService fertilizerService,
                            PestControlService pestControlService,
                            TechniqueService techniqueService,
                            CropGuidanceService cropGuidanceService) {
        this.fertilizerService = fertilizerService;
        this.pestControlService = pestControlService;
        this.techniqueService = techniqueService;
        this.cropGuidanceService = cropGuidanceService;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getStats() {
        long fertCount = fertilizerService.count();
        long pestCount = pestControlService.count();
        long techCount = techniqueService.count();
        long cropCount = cropGuidanceService.count();

        List<FertilizerDto> featuredFertilizers = fertilizerService.findAll(null, null).stream().limit(3).toList();
        List<PestControlDto> featuredPestControls = pestControlService.findAll(null, null).stream().limit(3).toList();
        List<TechniqueDto> featuredTechniques = techniqueService.findAll(null, null).stream().limit(3).toList();
        List<CropGuidanceDto> featuredCrops = cropGuidanceService.findAll(null, null, null).stream().limit(4).toList();

        return new DashboardStatsDto(
                fertCount,
                pestCount,
                techCount,
                cropCount,
                fertCount + pestCount + techCount + cropCount,
                featuredFertilizers,
                featuredPestControls,
                featuredTechniques,
                featuredCrops
        );
    }
}
