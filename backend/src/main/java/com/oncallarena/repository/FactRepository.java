package com.oncallarena.repository;

import com.oncallarena.entity.Fact;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FactRepository extends JpaRepository<Fact, Long> {
    List<Fact> findByClueIdIn(List<Long> clueIds);
}