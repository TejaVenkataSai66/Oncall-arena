package com.oncallarena.repository;

import com.oncallarena.entity.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    Optional<Attempt> findByIdAndUserId(Long id, Long userId);

    @Query("""
            SELECT a.incident.id, MAX(a.score)
            FROM Attempt a
            WHERE a.user.id = :userId AND a.status = 'SUBMITTED' AND a.score IS NOT NULL
            GROUP BY a.incident.id
            """)
    List<Object[]> findBestScoresPerIncident(@Param("userId") Long userId);


    List<Attempt> findByUserIdOrderByStartedAtDesc(Long userId);
}