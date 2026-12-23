package com.incidentassistant.quality;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.matching.MatchResult;
import java.util.List;

/** Compares the bot's answer with the expected one. */
final class AnswerJudge {
    private AnswerJudge() {}

    static Outcome judge(TestQuestion question, MatchResult result) {
        return switch (result) {
            case MatchResult.ErrorCode(Fix fix) -> direct(question, fix.problem());
            case MatchResult.Clear(String problem) -> direct(question, problem);
            case MatchResult.Choices(List<String> problems) ->
                question.hasFix() && problems.contains(question.expected()) ? Outcome.OFFERED : Outcome.MISSED;
            case MatchResult.NoFix _, MatchResult.Unknown _ -> question.hasFix() ? Outcome.MISSED : Outcome.CORRECT;
        };
    }

    /** How much of the answer is about the question, in percent. One right option among three unrelated ones counts as a third. */
    static int relevance(TestQuestion question, MatchResult result) {
        return switch (judge(question, result)) {
            case CORRECT -> 100;
            case OFFERED -> result instanceof MatchResult.Choices(List<String> problems) ? Math.round(100f / problems.size()) : 0;
            case MISSED, WRONG -> 0;
        };
    }

    private static Outcome direct(TestQuestion question, String problem) {
        return problem.equals(question.expected()) ? Outcome.CORRECT : Outcome.WRONG;
    }
}
