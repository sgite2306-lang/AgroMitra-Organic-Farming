package com.agromitra.repository;

import com.agromitra.entity.OrganicFertilizer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FertilizerRepository extends JpaRepository<OrganicFertilizer, Long> {

    Optional<OrganicFertilizer> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("""
            SELECT f FROM OrganicFertilizer f
            WHERE (:category IS NULL OR LOWER(f.category) = LOWER(:category))
              AND (:q IS NULL
                   OR LOWER(f.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(f.description) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(f.ingredients) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(f.benefits) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(f.bestForCrops) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY f.name ASC
            """)
    List<OrganicFertilizer> search(@Param("q") String query, @Param("category") String category);
}
