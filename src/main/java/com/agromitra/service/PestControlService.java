package com.agromitra.service;

import com.agromitra.dto.PestControlDto;
import com.agromitra.entity.CropGuidance;
import com.agromitra.entity.PestControl;
import com.agromitra.exception.ConflictException;
import com.agromitra.exception.ResourceNotFoundException;
import com.agromitra.repository.CropGuidanceRepository;
import com.agromitra.repository.PestControlRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.agromitra.service.FertilizerService.blankToNull;
import static com.agromitra.service.FertilizerService.resolveImage;

@Service
public class PestControlService {

    private static final String DEFAULT_IMAGE = "/assets/images/pest-control.svg";

    private final PestControlRepository pestControlRepository;
    private final CropGuidanceRepository cropGuidanceRepository;

    public PestControlService(PestControlRepository pestControlRepository,
                              CropGuidanceRepository cropGuidanceRepository) {
        this.pestControlRepository = pestControlRepository;
        this.cropGuidanceRepository = cropGuidanceRepository;
    }

    @Transactional(readOnly = true)
    public List<PestControlDto> findAll(String query, String category) {
        return pestControlRepository.search(blankToNull(query), blankToNull(category))
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PestControlDto findById(Long id) {
        return toDto(getEntityOrThrow(id));
    }

    @Transactional
    public PestControlDto create(PestControlDto dto) {
        String name = dto.name().trim();
        if (pestControlRepository.findByNameIgnoreCase(name).isPresent()) {
            throw new ConflictException("A pest control guide named '" + name + "' already exists.");
        }
        PestControl entity = new PestControl();
        applyDto(entity, dto);
        return toDto(pestControlRepository.save(entity));
    }

    @Transactional
    public PestControlDto update(Long id, PestControlDto dto) {
        PestControl entity = getEntityOrThrow(id);
        String name = dto.name().trim();
        if (pestControlRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Another pest control guide named '" + name + "' already exists.");
        }
        applyDto(entity, dto);
        return toDto(pestControlRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        PestControl entity = getEntityOrThrow(id);
        List<CropGuidance> linkedCrops = cropGuidanceRepository.findByRecommendedPestControlId(id);
        for (CropGuidance crop : linkedCrops) {
            crop.setRecommendedPestControl(null);
        }
        if (!linkedCrops.isEmpty()) {
            cropGuidanceRepository.saveAll(linkedCrops);
        }
        pestControlRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public long count() {
        return pestControlRepository.count();
    }

    public PestControl getEntityOrThrow(Long id) {
        return pestControlRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pest control guide not found with ID: " + id));
    }

    private void applyDto(PestControl entity, PestControlDto dto) {
        entity.setName(dto.name().trim());
        entity.setPestTarget(dto.pestTarget().trim());
        entity.setCategory(dto.category().trim());
        entity.setDescription(dto.description().trim());
        entity.setIngredients(dto.ingredients().trim());
        entity.setPreparationMethod(dto.preparationMethod().trim());
        entity.setApplicationMethod(dto.applicationMethod().trim());
        entity.setPrecautions(dto.precautions().trim());
        entity.setEffectivenessNotes(dto.effectivenessNotes().trim());
        entity.setImageUrl(resolveImage(dto.imageUrl(), DEFAULT_IMAGE));
    }

    public PestControlDto toDto(PestControl p) {
        return new PestControlDto(
                p.getId(),
                p.getName(),
                p.getPestTarget(),
                p.getCategory(),
                p.getDescription(),
                p.getIngredients(),
                p.getPreparationMethod(),
                p.getApplicationMethod(),
                p.getPrecautions(),
                p.getEffectivenessNotes(),
                p.getImageUrl() != null ? p.getImageUrl() : DEFAULT_IMAGE,
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
