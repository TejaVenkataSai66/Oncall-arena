package com.oncallarena.repository;

import com.oncallarena.entity.AttemptAction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AttemptActionRepository extends JpaRepository<AttemptAction, Long> {
    List<AttemptAction> findByAttemptIdOrderByCreatedAtAsc(Long attemptId);
    List<AttemptAction> findByAttemptIdAndType(Long attemptId, AttemptAction.ActionType type);
}