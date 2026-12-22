package com.oncallarena.service;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class StandardScoringStrategyTest {

    private final StandardScoringStrategy strategy =
            new StandardScoringStrategy(40, 30, List.of(7, 7, 6), 10, 20);

    @Test
    void perfectRunScores100() {
        var result = strategy.calculate(true, true, 3, 600, List.of());
        assertThat(result.totalScore()).isEqualTo(100);
    }

    @Test
    void partialCluesAndHintsAndOvertime() {
        var result = strategy.calculate(true, false, 2, 1500, List.of(5, 10));
        // 40 (cause) + 0 (fix) + 14 (2 clues) + 0 (over 20m) - 15 (hints) = 39
        assertThat(result.totalScore()).isEqualTo(39);
    }

    @Test
    void scoreNeverDropsBelowZero() {
        var result = strategy.calculate(false, false, 0, 2000, List.of(5, 10, 15));
        assertThat(result.totalScore()).isEqualTo(0);
    }
}