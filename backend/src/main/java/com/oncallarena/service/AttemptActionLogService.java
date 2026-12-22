package com.oncallarena.service;

import com.oncallarena.entity.Attempt;
import com.oncallarena.entity.AttemptAction;
import com.oncallarena.repository.AttemptActionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AttemptActionLogService {

    private final AttemptActionRepository actionRepository;

    public AttemptActionLogService(AttemptActionRepository actionRepository) {
        this.actionRepository = actionRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(Attempt attempt, AttemptAction.ActionType type, String jsonPayload) {
        AttemptAction action = new AttemptAction();
        action.setAttempt(attempt);
        action.setType(type);
        action.setPayload(jsonPayload);
        actionRepository.save(action);
    }
}