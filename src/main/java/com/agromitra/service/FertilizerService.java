package com.agromitra.service;

import com.agromitra.dto.FertilizerDto;
import com.agromitra.entity.CropGuidance;
import com.agromitra.entity.OrganicFertilizer;
import com.agromitra.exception.ConflictException;
import com.agromitra.exception.ResourceNotFoundException;
import com.agromitra.repository.CropGuidanceRepository;
import com.agromitra.repository.FertilizerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FertilizerService {

    private static final String DEFAULT_IMAGE = "/assets/images/fertilizer.svg";

    private final FertilizerRepository fertilizerRepository;
    private final CropGuidanceRepository cropGuidanceRepository;

    public FertilizerService(FertilizerRepository fertilizerRepository,
                             CropGuidanceRepository cropGuidanceRepository) {
        this.fertilizerRepository = fertilizerRepository;
        this.cropGuidanceRepository = cropGuidanceRepository;
    }

    @Transactional(readOnly = true)
    public List<FertilizerDto> findAll(String query, String category) {
        return fertilizerRepository.search(blankToNull(query), blankToNull(category))
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public FertilizerDto findById(Long id) {
        return toDto(getEntityOrThrow(id));
    }

    @Transactional
    public FertilizerDto create(FertilizerDto dto) {
        String name = dto.name().trim();
        if (fertilizerRepository.findByNameIgnoreCase(name).isPresent()) {
            throw new ConflictException("An organic fertilizer named '" + name + "' already exists.");
        }
        OrganicFertilizer entity = new OrganicFertilizer();
        applyDto(entity, dto);
        return toDto(fertilizerRepository.save(entity));
    }

    @Transactional
    public FertilizerDto update(Long id, FertilizerDto dto) {
        OrganicFertilizer entity = getEntityOrThrow(id);
        String name = dto.name().trim();
        if (fertilizerRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Another organic fertilizer named '" + name + "' already exists.");
        }
        applyDto(entity, dto);
        return toDto(fertilizerRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        OrganicFertilizer entity = getEntityOrThrow(id);
        List<CropGuidance> linkedCrops = cropGuidanceRepository.findByRecommendedFertilizerId(id);
        for (CropGuidance crop : linkedCrops) {
            crop.setRecommendedFertilizer(null);
        }
        if (!linkedCrops.isEmpty()) {
            cropGuidanceRepository.saveAll(linkedCrops);
        }
        fertilizerRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public long count() {
        return fertilizerRepository.count();
    }

    public OrganicFertilizer getEntityOrThrow(Long id) {
        return fertilizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organic fertilizer not found with ID: " + id));
    }

    private void applyDto(OrganicFertilizer entity, FertilizerDto dto) {
        entity.setName(dto.name().trim());
        entity.setCategory(dto.category().trim());
        entity.setDescription(dto.description().trim());
        entity.setIngredients(dto.ingredients().trim());
        entity.setPreparationMethod(dto.preparationMethod().trim());
        entity.setApplicationRate(dto.applicationRate().trim());
        entity.setBenefits(dto.benefits().trim());
        entity.setBestForCrops(dto.bestForCrops().trim());
        entity.setImageUrl(resolveImage(dto.imageUrl(), DEFAULT_IMAGE));
    }

    public FertilizerDto toDto(OrganicFertilizer f) {
        return new FertilizerDto(
                f.getId(),
                f.getName(),
                f.getCategory(),
                f.getDescription(),
                f.getIngredients(),
                f.getPreparationMethod(),
                f.getApplicationRate(),
                f.getBenefits(),
                f.getBestForCrops(),
                f.getImageUrl() != null ? f.getImageUrl() : DEFAULT_IMAGE,
                f.getCreatedAt(),
                f.getUpdatedAt()
        );
    }

    static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    static String resolveImage(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        String trimmed = value.trim();
        if (trimmed.startsWith("/") || trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            return trimmed;
        }
        return fallback;
    }
}
