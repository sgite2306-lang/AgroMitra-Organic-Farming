package com.agromitra.repository;

import com.agromitra.entity.CropGuidance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CropGuidanceRepository extends JpaRepository<CropGuidance, Long> {

    Optional<CropGuidance> findByCropNameIgnoreCase(String cropName);

    boolean existsByCropNameIgnoreCaseAndIdNot(String cropName, Long id);

    @Query("""
            SELECT c FROM CropGuidance c
            LEFT JOIN FETCH c.recommendedFertilizer
            LEFT JOIN FETCH c.recommendedPestControl
            WHERE (:cropType IS NULL OR LOWER(c.cropType) = LOWER(:cropType))
              AND (:season IS NULL OR LOWER(c.season) = LOWER(:season))
              AND (:q IS NULL
                   OR LOWER(c.cropName) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(c.cropType) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(c.season) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(c.soilType) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(c.organicNutrientPlan) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(c.pestManagementTips) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY c.cropName ASC
            """)
    List<CropGuidance> search(
            @Param("q") String query,
            @Param("cropType") String cropType,
            @Param("season") String season);

    @Query("""
            SELECT c FROM CropGuidance c
            LEFT JOIN FETCH c.recommendedFertilizer
            LEFT JOIN FETCH c.recommendedPestControl
            WHERE c.id = :id
            """)
    Optional<CropGuidance> findByIdWithRecommendations(@Param("id") Long id);

    List<CropGuidance> findByRecommendedFertilizerId(Long fertilizerId);

    List<CropGuidance> findByRecommendedPestControlId(Long pestControlId);
}
