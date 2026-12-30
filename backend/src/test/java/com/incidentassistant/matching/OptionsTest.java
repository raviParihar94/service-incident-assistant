package com.incidentassistant.matching;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.matching.Meanings.TypeCandidate;
import java.util.List;
import org.junit.jupiter.api.Test;

class OptionsTest {
    private static final Candidate RECEIPT = new Candidate("Receipt", 0.80);
    private static final Candidate IRN = new Candidate("IRN", 0.75);
    private static final Candidate STOCK = new Candidate("Stock", 0.60);

    private static List<String> options(Meanings meaning, String byWords) {
        return ProblemMatcher.options(meaning, byWords).stream()
                .map(Choice::label)
                .toList();
    }

    private static TypeCandidate type(String name, double score) {
        return new TypeCandidate(name.hashCode(), name, score);
    }

    @Test
    void optionsFarFromTheBestMeaningAreRemoved() {
        assertThat(options(new Meanings(List.of(RECEIPT, IRN, STOCK), List.of()), "Stock"))
                .containsExactly("Receipt", "IRN");
    }

    @Test
    void bestMatchByWordsComesSecond() {
        assertThat(options(new Meanings(List.of(RECEIPT, new Candidate("Job card", 0.78), IRN), List.of()), "IRN"))
                .containsExactly("Receipt", "IRN", "Job card");
    }

    @Test
    void theUserIsNotLeftWithoutOptionsWhenOnlyTheWordsMatch() {
        assertThat(options(
                        new Meanings(List.of(new Candidate("IRN", 0.45), new Candidate("Stock", 0.3)), List.of()),
                        "Stock"))
                .containsExactly("Stock");
    }

    @Test
    void typesWithoutAFixAreOfferedNextToProblemsWithAFix() {
        assertThat(options(
                        new Meanings(
                                List.of(IRN, STOCK),
                                List.of(type("Gate pass", 0.78), type("Warranty", 0.72), type("Discount", 0.71))),
                        null))
                .containsExactly("Gate pass", "IRN", "Warranty");
    }

    @Test
    void aProblemWithAFixIsNotPushedOutByTypesWithoutOne() {
        List<TypeCandidate> types = List.of(
                type("Outside work", 0.70),
                type("Technician work", 0.65),
                type("Parts issue", 0.64),
                type("Parts return", 0.63));
        assertThat(options(new Meanings(List.of(new Candidate("Stock", 0.61)), types), null))
                .containsExactly("Outside work", "Technician work", "Stock");
        assertThat(options(new Meanings(List.of(new Candidate("Stock", 0.59)), types), null))
                .containsExactly("Outside work", "Technician work", "Parts issue");
    }

    @Test
    void aWeakTypeIsNotOffered() {
        assertThat(options(new Meanings(List.of(), List.of(type("Gate pass", 0.49))), null))
                .isEmpty();
    }

    @Test
    void aTicketWithoutAskingNeedsOneTypeClearlyAheadOfAllOthers() {
        assertThat(ProblemMatcher.typeWithoutFix(
                        new Meanings(List.of(STOCK), List.of(type("Gate pass", 0.78), type("Warranty", 0.69)))))
                .isPresent();
        assertThat(ProblemMatcher.typeWithoutFix(
                        new Meanings(List.of(STOCK), List.of(type("Gate pass", 0.78), type("Warranty", 0.75)))))
                .isEmpty();
        assertThat(ProblemMatcher.typeWithoutFix(new Meanings(List.of(IRN), List.of(type("Gate pass", 0.78)))))
                .isEmpty();
        assertThat(ProblemMatcher.typeWithoutFix(new Meanings(List.of(), List.of(type("Gate pass", 0.64)))))
                .isEmpty();
    }
}
