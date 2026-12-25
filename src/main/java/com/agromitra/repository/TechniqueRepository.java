package com.agromitra.repository;

import com.agromitra.entity.SustainableTechnique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface TechniqueRepository extends JpaRepository<SustainableTechnique, Long> {

    Optional<SustainableTechnique> findByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);

    @Query("""
            SELECT t FROM SustainableTechnique t
            WHERE (:category IS NULL OR LOWER(t.category) = LOWER(:category))
              AND (:q IS NULL
                   OR LOWER(t.title) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(t.summary) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(t.detailedSteps) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(t.benefits) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(t.seasonApplicability) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY t.title ASC
            """)
    List<SustainableTechnique> search(@Param("q") String query, @Param("category") String category);
}
