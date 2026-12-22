package com.oncallarena.repository;

import com.oncallarena.entity.AiCall;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiCallRepository extends JpaRepository<AiCall, Long> {
    List<AiCall> findByAttemptIdOrderByCreatedAtAsc(Long attemptId);
}