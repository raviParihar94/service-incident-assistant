package com.incidentassistant.matching;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class OptionNoiseTest {
    private static final List<Candidate> MEANING = List.of(new Candidate("Receipt", 0.80), new Candidate("IRN", 0.75), new Candidate("Stock", 0.60));

    @Test
    void optionsFarFromTheBestMeaningAreRemovedAndTheOrderStays() {
        assertThat(ProblemMatcher.withoutNoise(List.of("IRN", "Receipt", "Stock"), MEANING)).containsExactly("IRN", "Receipt");
    }

    @Test
    void theUserIsNeverLeftWithoutOptions() {
        assertThat(ProblemMatcher.withoutNoise(List.of("Stock"), MEANING)).containsExactly("Stock");
    }
}
