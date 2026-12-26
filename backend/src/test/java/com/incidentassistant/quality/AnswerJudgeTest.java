package com.incidentassistant.quality;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.matching.Choice;
import com.incidentassistant.matching.MatchResult;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class AnswerJudgeTest {
    private static final TestQuestion STOCK = new TestQuestion(QuestionSet.CHECK, "Stock zero", null, "stock nil");
    private static final TestQuestion WEATHER = new TestQuestion(QuestionSet.CHECK, null, null, "weather today");
    private static final TestQuestion GATE_PASS =
            new TestQuestion(QuestionSet.CHECK, null, "Gate pass", "gate pass not created");

    private static MatchResult problems(String... names) {
        return new MatchResult.Choices(
                Stream.of(names).map(name -> new Choice(name, null)).toList());
    }

    @Test
    void rightProblemIsCorrect() {
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.Clear("Stock zero")))
                .isEqualTo(Outcome.CORRECT);
    }

    @Test
    void rightProblemAmongChoicesIsOffered() {
        assertThat(AnswerJudge.judge(STOCK, problems("IRN", "Stock zero"))).isEqualTo(Outcome.OFFERED);
    }

    @Test
    void choicesWithoutRightProblemOrNoAnswerIsMissed() {
        assertThat(AnswerJudge.judge(STOCK, problems("IRN"))).isEqualTo(Outcome.MISSED);
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.Unknown())).isEqualTo(Outcome.MISSED);
    }

    @Test
    void stepsOfAnotherProblemAreWrong() {
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.Clear("IRN"))).isEqualTo(Outcome.WRONG);
        assertThat(AnswerJudge.judge(WEATHER, new MatchResult.Clear("IRN"))).isEqualTo(Outcome.WRONG);
    }

    @Test
    void answerRelevanceFallsWithEveryUnrelatedOption() {
        assertThat(AnswerJudge.relevance(STOCK, new MatchResult.Clear("Stock zero")))
                .isEqualTo(100);
        assertThat(AnswerJudge.relevance(STOCK, problems("Stock zero"))).isEqualTo(100);
        assertThat(AnswerJudge.relevance(STOCK, problems("IRN", "Stock zero"))).isEqualTo(50);
        assertThat(AnswerJudge.relevance(STOCK, problems("IRN"))).isZero();
        assertThat(AnswerJudge.relevance(WEATHER, new MatchResult.Unknown())).isEqualTo(100);
        assertThat(AnswerJudge.relevance(WEATHER, problems("IRN"))).isZero();
    }

    @Test
    void unknownIsTheCorrectAnswerWhenThereIsNoFix() {
        assertThat(AnswerJudge.judge(WEATHER, new MatchResult.Unknown())).isEqualTo(Outcome.CORRECT);
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.NoFix(1, "Weather")))
                .isEqualTo(Outcome.MISSED);
        assertThat(AnswerJudge.judge(WEATHER, problems("IRN"))).isEqualTo(Outcome.MISSED);
    }

    @Test
    void theRightTypeCountsWhenThereIsNoFix() {
        assertThat(AnswerJudge.judge(GATE_PASS, new MatchResult.NoFix(1, "Gate pass")))
                .isEqualTo(Outcome.CORRECT);
        assertThat(AnswerJudge.judge(GATE_PASS, new MatchResult.NoFix(2, "Warranty")))
                .isEqualTo(Outcome.MISSED);
        assertThat(AnswerJudge.judge(
                        GATE_PASS,
                        new MatchResult.Choices(List.of(new Choice("Warranty", 2L), new Choice("Gate pass", 1L)))))
                .isEqualTo(Outcome.OFFERED);
        assertThat(AnswerJudge.judge(GATE_PASS, problems("IRN"))).isEqualTo(Outcome.MISSED);
    }

    @Test
    void anyTypeIsUselessForAnOffTopicQuestion() {
        assertThat(AnswerJudge.judge(WEATHER, new MatchResult.NoFix(1, "Gate pass")))
                .isEqualTo(Outcome.MISSED);
        assertThat(AnswerJudge.judge(WEATHER, new MatchResult.Choices(List.of(new Choice("Gate pass", 1L)))))
                .isEqualTo(Outcome.MISSED);
    }
}
