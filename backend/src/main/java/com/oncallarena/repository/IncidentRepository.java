package com.oncallarena.repository;

import com.oncallarena.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    boolean existsBySlug(String slug);

    @Query("""
            SELECT i FROM Incident i
            WHERE i.published = true
              AND (:topic IS NULL OR LOWER(i.topic) = LOWER(:topic))
              AND (:difficulty IS NULL OR i.difficulty = :difficulty)
              AND (:q IS NULL OR LOWER(i.title) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(i.alert) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY i.id ASC
            """)
    List<Incident> searchPublished(
            @Param("topic") String topic,
            @Param("difficulty") Incident.Difficulty difficulty,
            @Param("q") String q);
}