package com.incidentassistant.quality;

import com.incidentassistant.ai.MeaningEncoder;
import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.incident.SimilarIncident;
import com.incidentassistant.matching.Choice;
import com.incidentassistant.matching.MatchResult;
import com.incidentassistant.matching.ProblemMatcher;
import com.incidentassistant.matching.SimilarIncidents;
import java.util.List;
import org.springframework.stereotype.Service;

/** Runs the same ProblemMatcher as the chat, so the result describes the real chat. Measures as a dealer sees it. */
@Service
class AccuracyService {
    private static final int CLOSEST = 5;
    private static final String NO_FIX = "No fix: ";

    private final TestQuestions questions;
    private final ProblemMatcher matcher;
    private final FixRepository fixes;
    private final SimilarIncidents similar;
    private final MeaningEncoder encoder;
    private final AccuracyRepository runs;

    AccuracyService(
            TestQuestions questions,
            ProblemMatcher matcher,
            FixRepository fixes,
            SimilarIncidents similar,
            MeaningEncoder encoder,
            AccuracyRepository runs) {
        this.questions = questions;
        this.matcher = matcher;
        this.fixes = fixes;
        this.similar = similar;
        this.encoder = encoder;
        this.runs = runs;
    }

    AccuracyPage page() {
        return new AccuracyPage(runs.latest().orElse(null), runs.history(), runs.live());
    }

    AccuracyReport runAndSave(String user) {
        AccuracyReport report = measure(QuestionSet.CHECK);
        runs.save(report, user);
        return report;
    }

    AccuracyReport measure(QuestionSet set) {
        boolean aiUsed = encoder.enabled() && encoder.encodeQuestion("test").isPresent();
        return AccuracyReport.of(questions.of(set).stream().map(this::judge).toList(), aiUsed);
    }

    private JudgedAnswer judge(TestQuestion question) {
        MatchResult result = matcher.match(question.text(), false);
        return new JudgedAnswer(
                question.text(),
                question.hasFix() || question.type() == null ? question.expected() : NO_FIX + question.type(),
                answered(result),
                AnswerJudge.judge(question, result),
                relevance(question),
                AnswerJudge.relevance(question, result));
    }

    private static List<String> answered(MatchResult result) {
        return switch (result) {
            case MatchResult.ErrorCode(Fix fix) -> List.of(fix.problem());
            case MatchResult.Clear(String problem) -> List.of(problem);
            case MatchResult.Choices(List<Choice> options) ->
                options.stream()
                        .map(o -> o.hasFix() ? o.label() : NO_FIX + o.label())
                        .toList();
            case MatchResult.NoFix(long _, String type) -> List.of(NO_FIX + type);
            case MatchResult.Unknown() -> List.of();
        };
    }

    private Integer relevance(TestQuestion question) {
        if (!question.hasFix()) return null;
        String type = fixes.approvedFor(question.expected(), false).stream()
                .findFirst()
                .map(Fix::type)
                .orElse(null);
        List<SimilarIncident> closest =
                similar.find(question.text(), null).stream().limit(CLOSEST).toList();
        if (closest.isEmpty()) return 0;
        return (int) (100 * closest.stream().filter(i -> i.type().equals(type)).count() / closest.size());
    }
}
