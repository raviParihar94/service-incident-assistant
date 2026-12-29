package com.incidentassistant.matching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FullTextsTest {
    /** A second full stop is enough to change what the model understands. It cost 4 points in the top 5. */
    @Test
    void sentencesAreJoinedWithOneFullStop() {
        assertThat(FullTexts.join("Screen is blank", "Cleared the filter.", "Opened the list\nCleared the filter."))
                .isEqualTo("Screen is blank. Cleared the filter. Opened the list. Cleared the filter");
    }

    @Test
    void notesThatSayNothingAndMissingPartsAreLeftOut() {
        assertThat(FullTexts.join("Screen is blank", "Issue is resolved hence closing ticket", null))
                .isEqualTo("Screen is blank");
        assertThat(FullTexts.join("Screen is blank", null, " ")).isEqualTo("Screen is blank");
    }
}
