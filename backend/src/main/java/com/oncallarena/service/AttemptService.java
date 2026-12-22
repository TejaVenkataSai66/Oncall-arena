package com.oncallarena.service;

import com.oncallarena.dto.*;
import com.oncallarena.entity.*;
import com.oncallarena.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
public class AttemptService {

    private final AttemptRepository attemptRepository;
    private final AttemptActionRepository actionRepository;
    private final IncidentRepository incidentRepository;
    private final ClueRepository clueRepository;
    private final HintRepository hintRepository;
    private final IncidentOptionRepository optionRepository;
    private final UserRepository userRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final ScoringStrategy scoringStrategy;
    private final AttemptActionLogService actionLogService;
    private final ObjectMapper objectMapper;
    private final int timeLimitMinutes;

    public AttemptService(
            AttemptRepository attemptRepository,
            AttemptActionRepository actionRepository,
            IncidentRepository incidentRepository,
            ClueRepository clueRepository,
            HintRepository hintRepository,
            IncidentOptionRepository optionRepository,
            UserRepository userRepository,
            LeaderboardRepository leaderboardRepository,
            ScoringStrategy scoringStrategy,
            AttemptActionLogService actionLogService,
            ObjectMapper objectMapper,
            @Value("${app.attempt.time-limit-minutes}") int timeLimitMinutes) {
        this.attemptRepository = attemptRepository;
        this.actionRepository = actionRepository;
        this.incidentRepository = incidentRepository;
        this.clueRepository = clueRepository;
        this.hintRepository = hintRepository;
        this.optionRepository = optionRepository;
        this.userRepository = userRepository;
        this.leaderboardRepository = leaderboardRepository;
        this.scoringStrategy = scoringStrategy;
        this.actionLogService = actionLogService;
        this.objectMapper = objectMapper;
        this.timeLimitMinutes = timeLimitMinutes;
    }

    @Transactional
    public StartAttemptResponse start(Long userId, Long incidentId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Incident incident = incidentRepository.findById(incidentId)
                .filter(Incident::isPublished)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found"));

        Attempt attempt = new Attempt();
        attempt.setUser(user);
        attempt.setIncident(incident);
        attempt.setStatus(Attempt.AttemptStatus.IN_PROGRESS);
        attempt = attemptRepository.save(attempt);

        return new StartAttemptResponse(
                attempt.getId(), incident.getId(), attempt.getStatus().name(),
                attempt.getStartedAt(), timeLimitMinutes);
    }

    @Transactional
    public ClueContentResponse openClue(Long userId, Long attemptId, Long clueId) {
        Attempt attempt = getActiveAttempt(userId, attemptId);
        Clue clue = clueRepository.findById(clueId)
                .filter(c -> c.getIncident().getId().equals(attempt.getIncident().getId()))
                .orElseThrow(() -> new IllegalArgumentException("Clue not found for this incident"));

        String payload = objectMapper.writeValueAsString(Map.of("clueId", clueId, "type", clue.getType().name()));
        boolean alreadyOpened = actionRepository
                .findByAttemptIdAndType(attemptId, AttemptAction.ActionType.CLUE_OPENED)
                .stream()
                .anyMatch(a -> a.getPayload() != null && a.getPayload().contains("\"clueId\":" + clueId));

        if (!alreadyOpened) {
            actionLogService.logAction(attempt, AttemptAction.ActionType.CLUE_OPENED, payload);
        }
        return new ClueContentResponse(clue.getId(), clue.getType().name(), clue.getContent());
    }

    @Transactional
    public HintResponse takeHint(Long userId, Long attemptId) {
        Attempt attempt = getActiveAttempt(userId, attemptId);
        int taken = actionRepository.findByAttemptIdAndType(attemptId, AttemptAction.ActionType.HINT_TAKEN).size();
        int nextLevel = taken + 1;
        if (nextLevel > 3) {
            throw new IllegalStateException("All 3 hints have already been used");
        }

        Hint hint = hintRepository.findByIncidentIdAndLevel(attempt.getIncident().getId(), nextLevel)
                .orElseThrow(() -> new IllegalStateException("Hint not configured"));

        String payload = objectMapper.writeValueAsString(Map.of("level", hint.getLevel(), "cost", hint.getCost()));
        actionLogService.logAction(attempt, AttemptAction.ActionType.HINT_TAKEN, payload);
        return new HintResponse(hint.getLevel(), hint.getText(), hint.getCost());
    }

    @Transactional
    public ScorecardResponse submit(Long userId, Long attemptId, SubmitAttemptRequest req) {
        Attempt attempt = getActiveAttempt(userId, attemptId);
        Long incidentId = attempt.getIncident().getId();

        List<IncidentOption> options = optionRepository.findByIncidentId(incidentId);
        IncidentOption selectedCause = findOption(options, req.causeOptionId(), IncidentOption.OptionKind.CAUSE);
        IncidentOption selectedFix = findOption(options, req.fixOptionId(), IncidentOption.OptionKind.FIX);

        List<Clue> clues = clueRepository.findByIncidentId(incidentId);
        Set<Long> distinctPickedClues = new HashSet<>(req.clueIds());
        int correctKeyClues = (int) clues.stream()
                .filter(c -> c.isKey() && distinctPickedClues.contains(c.getId()))
                .count();

        List<Integer> hintCosts = actionRepository
                .findByAttemptIdAndType(attemptId, AttemptAction.ActionType.HINT_TAKEN)
                .stream()
                .map(a -> {
                    try {
                        return ((Number) objectMapper.readValue(a.getPayload(), Map.class).get("cost")).intValue();
                    } catch (Exception e) {
                        return 0;
                    }
                })
                .toList();

        Instant now = Instant.now();
        long durationSeconds = Duration.between(attempt.getStartedAt(), now).getSeconds();

        ScoringStrategy.ScoreResult scoreResult = scoringStrategy.calculate(
                selectedCause.isCorrect(),
                selectedFix.isCorrect(),
                correctKeyClues,
                durationSeconds,
                hintCosts
        );

        attempt.setStatus(Attempt.AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(now);
        attempt.setScore(scoreResult.totalScore());
        attempt.setSelectedCauseId(selectedCause.getId());
        attempt.setSelectedFixId(selectedFix.getId());
        attempt.setSelectedClueIds(objectMapper.writeValueAsString(req.clueIds()));
        attempt.setExplanation(req.explanation());
        attemptRepository.save(attempt);

        actionLogService.logAction(attempt, AttemptAction.ActionType.SUBMITTED,
                objectMapper.writeValueAsString(Map.of("score", scoreResult.totalScore())));

        updateLeaderboard(userId);

        String correctCauseText = options.stream()
                .filter(o -> o.getKind() == IncidentOption.OptionKind.CAUSE && o.isCorrect())
                .map(IncidentOption::getText).findFirst().orElse("");
        String correctFixText = options.stream()
                .filter(o -> o.getKind() == IncidentOption.OptionKind.FIX && o.isCorrect())
                .map(IncidentOption::getText).findFirst().orElse("");
        List<String> missedKeyClues = clues.stream()
                .filter(c -> c.isKey() && !distinctPickedClues.contains(c.getId()))
                .map(c -> c.getType().name())
                .toList();

        return new ScorecardResponse(
                attempt.getId(),
                scoreResult.totalScore(),
                scoreResult.rootCausePoints(),
                scoreResult.fixPoints(),
                scoreResult.cluePoints(),
                scoreResult.timePoints(),
                scoreResult.hintPenalty(),
                correctCauseText,
                correctFixText,
                missedKeyClues,
                attempt.getIncident().getExplanation(),
                durationSeconds,
                null
        );
    }

    private Attempt getActiveAttempt(Long userId, Long attemptId) {
        Attempt attempt = attemptRepository.findByIdAndUserId(attemptId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));
        if (attempt.getStatus() != Attempt.AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Attempt is already " + attempt.getStatus());
        }
        return attempt;
    }

    private IncidentOption findOption(List<IncidentOption> options, Long id, IncidentOption.OptionKind kind) {
        return options.stream()
                .filter(o -> o.getId().equals(id) && o.getKind() == kind)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid " + kind + " option"));
    }

    private void updateLeaderboard(Long userId) {
        List<Object[]> rows = attemptRepository.findBestScoresPerIncident(userId);
        int totalBest = rows.stream().mapToInt(r -> ((Number) r[1]).intValue()).sum();
        int solved = rows.size();

        LeaderboardEntry entry = leaderboardRepository.findById(userId).orElseGet(() -> {
            LeaderboardEntry e = new LeaderboardEntry();
            e.setUserId(userId);
            return e;
        });
        entry.setTotalBestScore(totalBest);
        entry.setIncidentsSolved(solved);
        entry.setUpdatedAt(Instant.now());
        leaderboardRepository.save(entry);
    }


    @Transactional(readOnly = true)
    public List<AttemptSummaryDto> listHistory(Long userId) {
        return attemptRepository.findByUserIdOrderByStartedAtDesc(userId).stream()
                .map(a -> {
                    Instant end = a.getSubmittedAt() != null ? a.getSubmittedAt() : Instant.now();
                    long duration = Duration.between(a.getStartedAt(), end).getSeconds();
                    return new AttemptSummaryDto(
                            a.getId(),
                            a.getIncident().getId(),
                            a.getIncident().getTitle(),
                            a.getIncident().getTopic(),
                            a.getIncident().getDifficulty().name(),
                            a.getStatus().name(),
                            a.getScore(),
                            a.getStartedAt(),
                            a.getSubmittedAt(),
                            duration
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public AttemptReplayDto getReplay(Long userId, Long attemptId) {
        Attempt attempt = attemptRepository.findByIdAndUserId(attemptId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));
        var actions = actionRepository.findByAttemptIdOrderByCreatedAtAsc(attemptId).stream()
                .map(act -> new AttemptReplayDto.ActionItemDto(
                        act.getId(), act.getType().name(), act.getPayload(), act.getCreatedAt()))
                .toList();

        return new AttemptReplayDto(
                attempt.getId(),
                attempt.getIncident().getTitle(),
                attempt.getStatus().name(),
                attempt.getScore(),
                attempt.getStartedAt(),
                attempt.getSubmittedAt(),
                attempt.getExplanation(),
                attempt.getAiFeedback(),
                actions
        );
    }
    @Transactional(readOnly = true)
    public String getIncidentTitleForAttempt(Long attemptId) {
        return attemptRepository.findById(attemptId)
                .map(a -> a.getIncident().getTitle())
                .orElse("Production Incident");
    }

    @Transactional
    public void saveAiFeedback(Long attemptId, String aiFeedbackJson) {
        attemptRepository.findById(attemptId).ifPresent(attempt -> {
            attempt.setAiFeedback(aiFeedbackJson);
            attemptRepository.save(attempt);
        });
    }
}