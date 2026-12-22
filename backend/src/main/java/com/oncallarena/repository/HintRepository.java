package com.oncallarena.repository;

import com.oncallarena.entity.Hint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface HintRepository extends JpaRepository<Hint, Long> {
    Optional<Hint> findByIncidentIdAndLevel(Long incidentId, int level);
}