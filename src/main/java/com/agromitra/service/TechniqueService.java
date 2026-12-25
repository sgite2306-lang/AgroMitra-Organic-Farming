package com.agromitra.service;

import com.agromitra.dto.TechniqueDto;
import com.agromitra.entity.SustainableTechnique;
import com.agromitra.exception.ConflictException;
import com.agromitra.exception.ResourceNotFoundException;
import com.agromitra.repository.TechniqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.agromitra.service.FertilizerService.blankToNull;
import static com.agromitra.service.FertilizerService.resolveImage;

@Service
public class TechniqueService {

    private static final String DEFAULT_IMAGE = "/assets/images/technique.svg";

    private final TechniqueRepository techniqueRepository;

    public TechniqueService(TechniqueRepository techniqueRepository) {
        this.techniqueRepository = techniqueRepository;
    }

    @Transactional(readOnly = true)
    public List<TechniqueDto> findAll(String query, String category) {
        return techniqueRepository.search(blankToNull(query), blankToNull(category))
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TechniqueDto findById(Long id) {
        return toDto(getEntityOrThrow(id));
    }

    @Transactional
    public TechniqueDto create(TechniqueDto dto) {
        String title = dto.title().trim();
        if (techniqueRepository.findByTitleIgnoreCase(title).isPresent()) {
            throw new ConflictException("A sustainable technique titled '" + title + "' already exists.");
        }
        SustainableTechnique entity = new SustainableTechnique();
        applyDto(entity, dto);
        return toDto(techniqueRepository.save(entity));
    }

    @Transactional
    public TechniqueDto update(Long id, TechniqueDto dto) {
        SustainableTechnique entity = getEntityOrThrow(id);
        String title = dto.title().trim();
        if (techniqueRepository.existsByTitleIgnoreCaseAndIdNot(title, id)) {
            throw new ConflictException("Another sustainable technique titled '" + title + "' already exists.");
        }
        applyDto(entity, dto);
        return toDto(techniqueRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        SustainableTechnique entity = getEntityOrThrow(id);
        techniqueRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public long count() {
        return techniqueRepository.count();
    }

    public SustainableTechnique getEntityOrThrow(Long id) {
        return techniqueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sustainable technique not found with ID: " + id));
    }

    private void applyDto(SustainableTechnique entity, TechniqueDto dto) {
        entity.setTitle(dto.title().trim());
        entity.setCategory(dto.category().trim());
        entity.setSummary(dto.summary().trim());
        entity.setDetailedSteps(dto.detailedSteps().trim());
        entity.setBenefits(dto.benefits().trim());
        entity.setResourceRequirements(dto.resourceRequirements().trim());
        entity.setSeasonApplicability(dto.seasonApplicability().trim());
        entity.setImageUrl(resolveImage(dto.imageUrl(), DEFAULT_IMAGE));
    }

    public TechniqueDto toDto(SustainableTechnique t) {
        return new TechniqueDto(
                t.getId(),
                t.getTitle(),
                t.getCategory(),
                t.getSummary(),
                t.getDetailedSteps(),
                t.getBenefits(),
                t.getResourceRequirements(),
                t.getSeasonApplicability(),
                t.getImageUrl() != null ? t.getImageUrl() : DEFAULT_IMAGE,
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
