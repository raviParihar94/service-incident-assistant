package com.incidentassistant.matching;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class QuestionSubjectTest {
    private static final List<String> PHRASES = List.of("irn not generated", "e-invoice not created", "irn error");
    private static final List<String> SCREENS = List.of("create invoice", "print invoice");

    @ParameterizedTest
    @ValueSource(
            strings = {
                "irn not generated",
                "irn not genrate",
                "irn is not getting generated today sir",
                "e-invoice creation error",
                "irn not generated in print invoice",
                "in invoice irn did not generated",
                "system says irn error",
                "e invoice not created"
            })
    void acceptsTheSameSubjectWithTyposFillersAndScreenNames(String question) {
        assertThat(QuestionSubject.fits(question, PHRASES, SCREENS)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "gate pass not generated",
                "invoice not generated",
                "irn cancel not working",
                "not generated",
                "general problem"
            })
    void rejectsAnotherSubjectOrAMissingOne(String question) {
        assertThat(QuestionSubject.fits(question, PHRASES, SCREENS)).isFalse();
    }
}
