package com.incidentassistant.quality;

import com.incidentassistant.ai.MeaningEncoder;
import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.incident.IncidentRepository;
import com.incidentassistant.incident.SimilarIncident;
import com.incidentassistant.matching.MatchResult;
import com.incidentassistant.matching.ProblemMatcher;
import com.incidentassistant.text.TextNormalizer;
import java.util.List;
import org.springframework.stereotype.Service;

/** Wahi ProblemMatcher chalata hai jo chat chalati hai, taaki naap asli chat ka ho. Dealer ki nazar se naapta hai. */
@Service
class AccuracyService {
    private static final int CLOSEST = 5;

    private final TestQuestions questions;
    private final ProblemMatcher matcher;
    private final FixRepository fixes;
    private final IncidentRepository incidents;
    private final TextNormalizer normalizer;
    private final MeaningEncoder encoder;
    private final AccuracyRepository runs;

    AccuracyService(TestQuestions questions, ProblemMatcher matcher, FixRepository fixes, IncidentRepository incidents,
                    TextNormalizer normalizer, MeaningEncoder encoder, AccuracyRepository runs) {
        this.questions = questions;
        this.matcher = matcher;
        this.fixes = fixes;
        this.incidents = incidents;
        this.normalizer = normalizer;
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
        return new JudgedAnswer(question.text(), question.expected(), answered(result), AnswerJudge.judge(question, result), relevance(question));
    }

    private static List<String> answered(MatchResult result) {
        return switch (result) {
            case MatchResult.ErrorCode(Fix fix) -> List.of(fix.problem());
            case MatchResult.Clear(String problem) -> List.of(problem);
            case MatchResult.Choices(List<String> problems) -> problems;
            case MatchResult.NoFix(long _, String type) -> List.of("No fix: " + type);
            case MatchResult.Unknown() -> List.of();
        };
    }

    private Integer relevance(TestQuestion question) {
        if (!question.hasFix()) return null;
        String type = fixes.approvedFor(question.expected(), false).stream().findFirst().map(Fix::type).orElse(null);
        List<SimilarIncident> closest = incidents.similar(normalizer.normalize(question.text()), null).stream().limit(CLOSEST).toList();
        if (closest.isEmpty()) return 0;
        return (int) (100 * closest.stream().filter(i -> i.type().equals(type)).count() / closest.size());
    }
}
