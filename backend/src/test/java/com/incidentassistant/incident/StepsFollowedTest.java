package com.incidentassistant.incident;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StepsFollowedTest {
    @Test
    void writtenStepsAreUsedOneOnEachLineWithoutTheirNumbers() {
        var s = StepsFollowed.of(
                "1. Opened the bill\n2) Checked the GSTIN\n\n- Saved again\nStep 4: Printed", "Saved again.");
        assertThat(s.steps()).containsExactly("Opened the bill", "Checked the GSTIN", "Saved again", "Printed");
        assertThat(s.written()).isTrue();
    }

    @Test
    void numberedStepsOnOneLineAreSeparated() {
        assertThat(StepsFollowed.of("1. Opened tax 4.5 screen 2. Changed HSN 8708 to 8714 3. Saved", null)
                        .steps())
                .containsExactly("Opened tax 4.5 screen", "Changed HSN 8708 to 8714", "Saved");
    }

    @Test
    void withoutWrittenStepsTheSolutionNoteIsSplitAndNothingIsAdded() {
        var s = StepsFollowed.of(null, "Corrected the customer GSTIN, then generated the IRN again.");
        assertThat(s.steps()).containsExactly("Corrected the customer GSTIN", "Generated the IRN again");
        assertThat(s.written()).isFalse();
        assertThat(StepsFollowed.of(" ", "Merged the two customer records.").steps())
                .containsExactly("Merged the two customer records");
    }

    @Test
    void nothingRecordedGivesNoSteps() {
        assertThat(StepsFollowed.of(null, null).steps()).isEmpty();
    }
}
