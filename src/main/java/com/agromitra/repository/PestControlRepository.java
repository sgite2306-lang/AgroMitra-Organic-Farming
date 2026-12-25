package com.agromitra.repository;

import com.agromitra.entity.PestControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface PestControlRepository extends JpaRepository<PestControl, Long> {

    Optional<PestControl> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("""
            SELECT p FROM PestControl p
            WHERE (:category IS NULL OR LOWER(p.category) = LOWER(:category))
              AND (:q IS NULL
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.pestTarget) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.ingredients) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.applicationMethod) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY p.name ASC
            """)
    List<PestControl> search(@Param("q") String query, @Param("category") String category);
}
