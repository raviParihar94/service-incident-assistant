package com.incidentassistant.quality;

import java.util.List;
import java.util.Objects;

/** accuracy: sahi jawab ya sahi option, percent mein. relevance: milte incidents kitne sahi type ke the, percent mein. */
record AccuracyReport(int accuracy, int relevance, int total, int correct, int offered, int missed, int wrong, boolean aiUsed,
                      List<JudgedAnswer> answers) {
    static AccuracyReport of(List<JudgedAnswer> answers, boolean aiUsed) {
        int correct = count(answers, Outcome.CORRECT);
        int offered = count(answers, Outcome.OFFERED);
        int accuracy = answers.isEmpty() ? 0 : Math.round(100f * (correct + offered) / answers.size());
        int relevance = (int) Math.round(answers.stream().map(JudgedAnswer::relevance).filter(Objects::nonNull)
            .mapToInt(Integer::intValue).average().orElse(0));
        return new AccuracyReport(accuracy, relevance, answers.size(), correct, offered, count(answers, Outcome.MISSED),
            count(answers, Outcome.WRONG), aiUsed, answers);
    }

    private static int count(List<JudgedAnswer> answers, Outcome outcome) {
        return (int) answers.stream().filter(a -> a.outcome() == outcome).count();
    }
}
