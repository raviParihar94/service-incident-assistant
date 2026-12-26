package com.incidentassistant.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;

class SolutionNoteTest {
    private static List<String> judgedWrong(String set, boolean saysHow) throws IOException {
        return new ClassPathResource("solution-notes.txt")
                .getContentAsString(StandardCharsets.UTF_8)
                .lines()
                .filter(l -> l.startsWith(set))
                .map(l -> l.split("\\s*\\|\\s*", 3))
                .filter(p -> p[1].equals("SAYS_HOW") == saysHow)
                .map(p -> p[2])
                .filter(note -> SolutionNote.saysHow(note) != saysHow)
                .toList();
    }

    @Test
    void examplesUsedForTheRuleAreJudgedRight() throws IOException {
        assertThat(judgedWrong("TUNE", true)).isEmpty();
        assertThat(judgedWrong("TUNE", false)).isEmpty();
    }

    /** Hiding a real solution is worse than showing an empty note, so the limits differ. */
    @Test
    void newNotesAreMostlyJudgedRight() throws IOException {
        assertThat(judgedWrong("CHECK", true)).hasSizeLessThanOrEqualTo(1);
        assertThat(judgedWrong("CHECK", false)).hasSizeLessThanOrEqualTo(3);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "[PHONE]", "12345"})
    void nothingWrittenSaysNothing(String note) {
        assertThat(SolutionNote.saysHow(note)).isFalse();
    }
}
