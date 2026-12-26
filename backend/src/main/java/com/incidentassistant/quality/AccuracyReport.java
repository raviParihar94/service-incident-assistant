package com.incidentassistant.quality;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * All values in percent. accuracy: right answer or right option. relevance: context relevance, similar incidents of
 * the right type.
 * answerRelevance: how much of what the bot showed is about the question, null in checks saved before it was measured.
 */
record AccuracyReport(
        int accuracy,
        int relevance,
        Integer answerRelevance,
        int total,
        int correct,
        int offered,
        int missed,
        int wrong,
        boolean aiUsed,
        List<JudgedAnswer> answers) {
    static AccuracyReport of(List<JudgedAnswer> answers, boolean aiUsed) {
        int correct = count(answers, Outcome.CORRECT);
        int offered = count(answers, Outcome.OFFERED);
        int accuracy = answers.isEmpty() ? 0 : Math.round(100f * (correct + offered) / answers.size());
        return new AccuracyReport(
                accuracy,
                average(answers, JudgedAnswer::relevance),
                average(answers, JudgedAnswer::answerRelevance),
                answers.size(),
                correct,
                offered,
                count(answers, Outcome.MISSED),
                count(answers, Outcome.WRONG),
                aiUsed,
                answers);
    }

    private static int average(List<JudgedAnswer> answers, Function<JudgedAnswer, Integer> value) {
        return (int) Math.round(answers.stream()
                .map(value)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0));
    }

    private static int count(List<JudgedAnswer> answers, Outcome outcome) {
        return (int) answers.stream().filter(a -> a.outcome() == outcome).count();
    }
}
