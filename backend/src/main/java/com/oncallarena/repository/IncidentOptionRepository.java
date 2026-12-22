package com.oncallarena.repository;

import com.oncallarena.entity.IncidentOption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentOptionRepository extends JpaRepository<IncidentOption, Long> {
    List<IncidentOption> findByIncidentId(Long incidentId);
}