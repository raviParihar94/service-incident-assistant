package com.incidentassistant.quality;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.matching.MatchResult;
import java.util.List;
import org.junit.jupiter.api.Test;

class AnswerJudgeTest {
    private static final TestQuestion STOCK = new TestQuestion(QuestionSet.CHECK, "Stock zero", "stock nil");
    private static final TestQuestion WEATHER = new TestQuestion(QuestionSet.CHECK, null, "weather today");

    @Test
    void rightProblemIsCorrect() {
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.Clear("Stock zero"))).isEqualTo(Outcome.CORRECT);
    }

    @Test
    void rightProblemAmongChoicesIsOffered() {
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.Choices(List.of("IRN", "Stock zero")))).isEqualTo(Outcome.OFFERED);
    }

    @Test
    void choicesWithoutRightProblemOrNoAnswerIsMissed() {
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.Choices(List.of("IRN")))).isEqualTo(Outcome.MISSED);
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.Unknown())).isEqualTo(Outcome.MISSED);
    }

    @Test
    void stepsOfAnotherProblemAreWrong() {
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.Clear("IRN"))).isEqualTo(Outcome.WRONG);
        assertThat(AnswerJudge.judge(WEATHER, new MatchResult.Clear("IRN"))).isEqualTo(Outcome.WRONG);
    }

    @Test
    void answerRelevanceFallsWithEveryUnrelatedOption() {
        assertThat(AnswerJudge.relevance(STOCK, new MatchResult.Clear("Stock zero"))).isEqualTo(100);
        assertThat(AnswerJudge.relevance(STOCK, new MatchResult.Choices(List.of("Stock zero")))).isEqualTo(100);
        assertThat(AnswerJudge.relevance(STOCK, new MatchResult.Choices(List.of("IRN", "Stock zero")))).isEqualTo(50);
        assertThat(AnswerJudge.relevance(STOCK, new MatchResult.Choices(List.of("IRN")))).isZero();
        assertThat(AnswerJudge.relevance(WEATHER, new MatchResult.Unknown())).isEqualTo(100);
        assertThat(AnswerJudge.relevance(WEATHER, new MatchResult.Choices(List.of("IRN")))).isZero();
    }

    @Test
    void unknownIsTheCorrectAnswerWhenThereIsNoFix() {
        assertThat(AnswerJudge.judge(WEATHER, new MatchResult.Unknown())).isEqualTo(Outcome.CORRECT);
        assertThat(AnswerJudge.judge(WEATHER, new MatchResult.NoFix(1, "Weather"))).isEqualTo(Outcome.CORRECT);
        assertThat(AnswerJudge.judge(STOCK, new MatchResult.NoFix(1, "Weather"))).isEqualTo(Outcome.MISSED);
        assertThat(AnswerJudge.judge(WEATHER, new MatchResult.Choices(List.of("IRN")))).isEqualTo(Outcome.MISSED);
    }
}
