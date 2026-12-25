package com.incidentassistant.matching;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.matching.Meanings.TypeCandidate;
import com.incidentassistant.text.TextNormalizer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

/** Decides from the user's words which problem it is and how sure that is. */
@Component
public class ProblemMatcher {
    // These limits were chosen on made-up data. Check the Accuracy page and adjust them with real data.
    private static final double CLEAR = 0.4;
    private static final double CLEAR_GAP = 0.08;
    /** Without AI, this much word similarity is enough to offer options. */
    private static final double SOME_WORDS = 0.12;
    /** With AI on and no match by meaning, words must be at least this similar. */
    private static final double MANY_WORDS = 0.25;
    // The three limits below are for nomic-embed-text. Measure again after changing the model.
    private static final double SAME_MEANING = 0.55;
    private static final double SAME_TYPE = 0.7;
    private static final double TYPE_GAP = 0.08;
    /** An option this much further away in meaning than the best one is noise. The right one was never lost on the TUNE questions. */
    private static final double OPTION_GAP = 0.08;
    private static final int MAX_CHOICES = 3;

    private final FixRepository fixes;
    private final WordSearch words;
    private final MeaningSearch meanings;
    private final TextNormalizer normalizer;

    ProblemMatcher(FixRepository fixes, WordSearch words, MeaningSearch meanings, TextNormalizer normalizer) {
        this.fixes = fixes;
        this.words = words;
        this.meanings = meanings;
        this.normalizer = normalizer;
    }

    public MatchResult match(String text, boolean internal) {
        Optional<Fix> coded = fixes.approvedByErrorCode(text, internal);
        if (coded.isPresent()) return new MatchResult.ErrorCode(coded.get());

        String question = normalizer.normalize(text);
        List<Candidate> byWords = words.rank(question, internal);
        if (isClear(byWords) && sameSubject(question, byWords.getFirst().problem(), internal))
            return new MatchResult.Clear(byWords.getFirst().problem());

        Optional<Meanings> meaning = meanings.find(question, internal);
        Optional<TypeCandidate> noFix = meaning.flatMap(ProblemMatcher::typeWithoutFix);
        if (noFix.isPresent()) return new MatchResult.NoFix(noFix.get().categoryId(), noFix.get().type());

        List<Candidate> byMeaning = meaning.map(Meanings::problems).orElse(List.of()).stream()
            .filter(c -> c.score() >= SAME_MEANING).toList();
        boolean wordsHelp = best(byWords) >= (meaning.isPresent() ? MANY_WORDS : SOME_WORDS);
        if (!wordsHelp && byMeaning.isEmpty()) return new MatchResult.Unknown();
        List<String> options = closest(byMeaning, byWords, wordsHelp);
        return new MatchResult.Choices(meaning.map(m -> withoutNoise(options, m.problems())).orElse(options));
    }

    /** Tells whether the user typed a new problem in the middle of a conversation. running: the problem that does not count as new, or null. */
    public boolean looksLikeNewProblem(String text, String running, boolean internal, double atLeast) {
        List<Candidate> ranked = words.rank(normalizer.normalize(text), internal);
        return best(ranked) >= atLeast && !ranked.getFirst().problem().equals(running)
            || fixes.approvedByErrorCode(text, internal).isPresent();
    }

    /** Similar spelling alone would start the IRN fix for "gate pass not generated". */
    private boolean sameSubject(String question, String problem, boolean internal) {
        List<Fix> found = fixes.approvedFor(problem, internal);
        List<String> phrases = Stream.concat(Stream.of(problem), found.stream().flatMap(f -> f.phrases().stream()))
            .map(normalizer::normalize).distinct().toList();
        return QuestionSubject.fits(question, phrases, found.stream().map(f -> normalizer.normalize(f.screen())).toList());
    }

    private static boolean isClear(List<Candidate> ranked) {
        double second = ranked.size() < 2 ? 0 : ranked.get(1).score();
        return best(ranked) >= CLEAR && best(ranked) - second >= CLEAR_GAP;
    }

    /** Past tickets match well, their type has no fix, and no problem with a fix is nearly as close. */
    private static Optional<TypeCandidate> typeWithoutFix(Meanings meaning) {
        return meaning.noFixTypes().stream().findFirst()
            .filter(t -> t.score() >= SAME_TYPE && t.score() - best(meaning.problems()) >= TYPE_GAP);
    }

    private static double best(List<Candidate> ranked) {
        return ranked.isEmpty() ? 0 : ranked.getFirst().score();
    }

    /** Unrelated options make a user doubt the right one, so only those close to the best meaning stay. */
    static List<String> withoutNoise(List<String> options, List<Candidate> byMeaning) {
        Set<String> near = byMeaning.stream().filter(c -> c.score() >= best(byMeaning) - OPTION_GAP).map(Candidate::problem).collect(Collectors.toSet());
        List<String> kept = options.stream().filter(near::contains).toList();
        return kept.isEmpty() ? options : kept;
    }

    /** Best by meaning, then best by words, then the rest. The AI only offers options and the user decides. */
    private static List<String> closest(List<Candidate> byMeaning, List<Candidate> byWords, boolean wordsHelp) {
        Set<String> names = new LinkedHashSet<>();
        if (byMeaning.isEmpty()) {
            byWords.forEach(c -> names.add(c.problem()));
        } else {
            names.add(byMeaning.getFirst().problem());
            if (wordsHelp) names.add(byWords.getFirst().problem());
            byMeaning.forEach(c -> names.add(c.problem()));
        }
        return names.stream().limit(MAX_CHOICES).toList();
    }
}
