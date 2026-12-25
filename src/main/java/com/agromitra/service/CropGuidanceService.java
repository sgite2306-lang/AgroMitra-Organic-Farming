package com.agromitra.service;

import com.agromitra.dto.CropGuidanceDto;
import com.agromitra.entity.CropGuidance;
import com.agromitra.entity.OrganicFertilizer;
import com.agromitra.entity.PestControl;
import com.agromitra.exception.ConflictException;
import com.agromitra.exception.ResourceNotFoundException;
import com.agromitra.repository.CropGuidanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.agromitra.service.FertilizerService.blankToNull;
import static com.agromitra.service.FertilizerService.resolveImage;

@Service
public class CropGuidanceService {

    private static final String DEFAULT_IMAGE = "/assets/images/crop.svg";

    private final CropGuidanceRepository cropGuidanceRepository;
    private final FertilizerService fertilizerService;
    private final PestControlService pestControlService;

    public CropGuidanceService(CropGuidanceRepository cropGuidanceRepository,
                               FertilizerService fertilizerService,
                               PestControlService pestControlService) {
        this.cropGuidanceRepository = cropGuidanceRepository;
        this.fertilizerService = fertilizerService;
        this.pestControlService = pestControlService;
    }

    @Transactional(readOnly = true)
    public List<CropGuidanceDto> findAll(String query, String cropType, String season) {
        return cropGuidanceRepository.search(blankToNull(query), blankToNull(cropType), blankToNull(season))
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CropGuidanceDto findById(Long id) {
        CropGuidance crop = cropGuidanceRepository.findByIdWithRecommendations(id)
                .orElseThrow(() -> new ResourceNotFoundException("Crop guide not found with ID: " + id));
        return toDto(crop);
    }

    @Transactional
    public CropGuidanceDto create(CropGuidanceDto dto) {
        String cropName = dto.cropName().trim();
        if (cropGuidanceRepository.findByCropNameIgnoreCase(cropName).isPresent()) {
            throw new ConflictException("A crop guide for '" + cropName + "' already exists.");
        }
        CropGuidance entity = new CropGuidance();
        applyDto(entity, dto);
        return toDto(cropGuidanceRepository.save(entity));
    }

    @Transactional
    public CropGuidanceDto update(Long id, CropGuidanceDto dto) {
        CropGuidance entity = cropGuidanceRepository.findByIdWithRecommendations(id)
                .orElseThrow(() -> new ResourceNotFoundException("Crop guide not found with ID: " + id));
        String cropName = dto.cropName().trim();
        if (cropGuidanceRepository.existsByCropNameIgnoreCaseAndIdNot(cropName, id)) {
            throw new ConflictException("Another crop guide for '" + cropName + "' already exists.");
        }
        applyDto(entity, dto);
        return toDto(cropGuidanceRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        CropGuidance entity = cropGuidanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Crop guide not found with ID: " + id));
        cropGuidanceRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public long count() {
        return cropGuidanceRepository.count();
    }

    private void applyDto(CropGuidance entity, CropGuidanceDto dto) {
        entity.setCropName(dto.cropName().trim());
        entity.setCropType(dto.cropType().trim());
        entity.setSeason(dto.season().trim());
        entity.setSoilType(dto.soilType().trim());
        entity.setWaterRequirement(dto.waterRequirement().trim());
        entity.setSpacing(dto.spacing().trim());
        entity.setDurationDays(dto.durationDays());
        entity.setOrganicNutrientPlan(dto.organicNutrientPlan().trim());
        entity.setPestManagementTips(dto.pestManagementTips().trim());
        entity.setHarvestNotes(dto.harvestNotes().trim());
        entity.setImageUrl(resolveImage(dto.imageUrl(), DEFAULT_IMAGE));

        if (dto.recommendedFertilizerId() != null) {
            OrganicFertilizer fertilizer = fertilizerService.getEntityOrThrow(dto.recommendedFertilizerId());
            entity.setRecommendedFertilizer(fertilizer);
        } else {
            entity.setRecommendedFertilizer(null);
        }

        if (dto.recommendedPestControlId() != null) {
            PestControl pestControl = pestControlService.getEntityOrThrow(dto.recommendedPestControlId());
            entity.setRecommendedPestControl(pestControl);
        } else {
            entity.setRecommendedPestControl(null);
        }
    }

    public CropGuidanceDto toDto(CropGuidance c) {
        OrganicFertilizer fert = c.getRecommendedFertilizer();
        PestControl pest = c.getRecommendedPestControl();
        return new CropGuidanceDto(
                c.getId(),
                c.getCropName(),
                c.getCropType(),
                c.getSeason(),
                c.getSoilType(),
                c.getWaterRequirement(),
                c.getSpacing(),
                c.getDurationDays(),
                c.getOrganicNutrientPlan(),
                c.getPestManagementTips(),
                c.getHarvestNotes(),
                fert != null ? fert.getId() : null,
                fert != null ? fert.getName() : null,
                pest != null ? pest.getId() : null,
                pest != null ? pest.getName() : null,
                c.getImageUrl() != null ? c.getImageUrl() : DEFAULT_IMAGE,
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}
