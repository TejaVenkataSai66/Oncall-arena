package com.oncallarena.repository;

import com.oncallarena.entity.Clue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClueRepository extends JpaRepository<Clue, Long> {
    List<Clue> findByIncidentId(Long incidentId);
}